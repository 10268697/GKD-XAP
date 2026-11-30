package li.gkd.app.service

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select
import li.gkd.app.appRuntimeReady
import li.gkd.app.appStartupFailure
import li.gkd.app.priv.CrashRecovery
import li.gkd.app.util.LogUtils

/**
 * 恢复自本地构建 APK（仓库 main 没有这个文件，且它从未进过 git —— source-paths.txt 里查不到）。
 * 本地包 manifest 额外声明了 li.gkd.app.receiver.BootReceiver 与
 * li.gkd.app.service.StatusServiceJobService，并出现 RECEIVE_BOOT_COMPLETED /
 * android.permission.BIND_JOB_SERVICE 两个字符串（CI 包里都没有）。
 *
 * 行号来自 debug 包 .line：JOB_ID/DELAY 常量、JobService 16-30、scheduleStatusServiceBootWake 33-49。
 */
private const val JOB_ID = 0x474b44 // 'G''K''D'

// 兜底周期。原先是一次性 10 秒，问题在于触发后不管开关状态都会把自己重新注册一遍，
// 于是「关掉常驻通知」之后仍然每 10 秒唤醒一次进程，成了停不下来的循环。
// 改成周期任务 + 统一由 reconcile 决定去留：开着就每 15 分钟补一次，关掉就 cancel。
private const val BOOT_WAKE_INTERVAL_MILLIS = 15 * 60 * 1_000L

internal fun shouldKeepStatusServiceBootWake(
    enabled: Boolean,
    notificationPermissionGranted: Boolean,
    foregroundServicePermissionGranted: Boolean,
): Boolean = enabled && notificationPermissionGranted && foregroundServicePermissionGranted

class StatusServiceJobService : JobService() {
    private val serviceScope = MainScope()
    private var wakeJob: Job? = null

    override fun onStartJob(params: JobParameters?): Boolean {
        params ?: return false
        // 先按偏好校准：关掉时这一步就把自己 cancel 了，不会再重新注册回去。
        if (!reconcileStatusServiceBootWake(applicationContext, installIfMissing = false)) return false
        if (StatusService.isRunning.value) return false
        wakeJob?.cancel()
        wakeJob = serviceScope.launch {
            // A failed migration ends this attempt. Only an explicit retry in the app can
            // open the runtime gate again; the persisted job must not form a retry loop.
            val ready = coroutineScope {
                val failed = async { appStartupFailure.filterNotNull().first() }
                try {
                    select {
                        appRuntimeReady.onAwait { true }
                        failed.onAwait { false }
                    }
                } finally {
                    failed.cancel()
                }
            }
            if (ready) {
                try {
                    StatusService.autoStart()
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    LogUtils.d("开机自启常驻通知失败", error)
                }
            }
            jobFinished(params, false)
            reconcileStatusServiceBootWake(applicationContext, installIfMissing = false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        wakeJob?.cancel()
        wakeJob = null
        // 周期任务本身已经有下一次排期，这里再要求快速重试只会反复唤醒进程。
        return false
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}

/**
 * 常驻通知自启兜底：BOOT_COMPLETED 在部分 ROM 上收不到，用 persisted Job 再拉一次。
 *
 * 这是 Job 的唯一增删入口 —— 开关变化、运行时就绪、Job 自己跑完都走这里，
 * 保证「要不要留这个 Job」只由 [StatusService.shouldKeepBootWake] 一处决定。
 */
internal fun reconcileStatusServiceBootWake(
    context: Context,
    installIfMissing: Boolean = true,
): Boolean = synchronized(StatusService.lifecycleLock) {
    val ready = appRuntimeReady.isCompleted
    val keep = !CrashRecovery.isRecoveryBlocked && appStartupFailure.value == null &&
        (!ready || StatusService.shouldKeepBootWake)
    // 运行时还没就绪就读不到真实偏好：保留已有 Job，但不要新装一个。
    if (keep && (!ready || !installIfMissing)) return@synchronized true

    val scheduler = context.getSystemService(JobScheduler::class.java) ?: return@synchronized keep
    if (!keep) {
        scheduler.cancel(JOB_ID)
        return@synchronized false
    }
    // 老版本装过的是一次性 Job，这里顺手迁移成周期任务；已经是周期任务就不要重置节奏。
    if (scheduler.getPendingJob(JOB_ID)?.isPeriodic != true) {
        val jobInfo = JobInfo.Builder(
            JOB_ID,
            ComponentName(context, StatusServiceJobService::class.java),
        ).setPersisted(true)
            .setPeriodic(BOOT_WAKE_INTERVAL_MILLIS)
            .build()
        val result = scheduler.schedule(jobInfo)
        if (result != JobScheduler.RESULT_SUCCESS) {
            LogUtils.d("注册常驻通知自启兜底失败: $result")
        }
    }
    true
}
