package li.gkd.app.service

import android.os.SystemClock
import androidx.lifecycle.lifecycleScope
import li.gkd.app.appRuntimeReady
import li.gkd.app.priv.CrashRecovery
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import li.gkd.app.text.UiStrings
import li.gkd.app.META
import li.gkd.app.a11y.useA11yServiceEnabledFlow
import li.gkd.app.app
import li.gkd.app.notif.NotificationCatalog
import li.gkd.app.permission.PermissionStates
import li.gkd.app.priv.PrivilegeServiceStatus
import li.gkd.app.priv.privilegeServiceStatusFlow
import li.gkd.app.priv.uiAutomationFlow
import li.gkd.app.store.AppStore
import li.gkd.app.store.AppStore.actionCountFlow
import li.gkd.app.store.AppStore.storeFlow
import li.gkd.app.notif.replaceNotificationTemplate
import li.gkd.app.data.appinfo.AppInfoRepository
import li.gkd.app.data.subscription.SubscriptionState
import li.gkd.app.ui.share.statusText
import li.gkd.app.util.IntentUtils
import kotlin.time.Duration.Companion.milliseconds

class StatusService : LifecycleHookService() {

    private val a11yServiceEnabledFlow by lazy { useA11yServiceEnabledFlow(lifecycleScope) }
    private fun statusTriple(): Triple<String, String, String?> {
        val abRunning = A11yService.isRunning.value
        val automationRunning = uiAutomationFlow.value != null
        val store = storeFlow.value
        val ruleSummary = SubscriptionState.ruleSummaryFlow.value
        val count = actionCountFlow.value
        val privilegeServiceStatus = privilegeServiceStatusFlow.value
        val title = if (store.useCustomNotifText) {
            store.customNotifTitle.replaceNotificationTemplate(ruleSummary, count)
        } else {
            META.appName
        }
        return if (PermissionStates.appOpsRestrictedFlow.value) {
            Triple(title, UiStrings.permission_restricted_reauthorize, "gkd://page/3")
        } else if (privilegeServiceStatus == PrivilegeServiceStatus.DisconnectedDesired) {
            Triple(title, UiStrings.privilege_service_connection_lost, "gkd://page/4")
        } else if (!automationRunning && !abRunning) {
            if (currentAppUseA11y) {
                val text = if (a11yServiceEnabledFlow.value) {
                    UiStrings.a11y_fault
                } else if (PermissionStates.writeSecureSettings.updateAndGet()) {
                    if (store.enableAutomator && store.enableBlockA11yAppList && a11yPartDisabledFlow.value) {
                        val name =
                            AppInfoRepository.appInfoMapFlow.value[topAppIdFlow.value]?.name ?: topAppIdFlow.value
                        UiStrings.service_partially_disabled_detail(name)
                    } else {
                        UiStrings.a11y_stopped
                    }
                } else {
                    UiStrings.a11y_unauthorized
                }
                Triple(title, text, defaultStatusNotification.uri)
            } else {
                val text =
                    if (store.enableAutomator && store.enableBlockA11yAppList && a11yPartDisabledFlow.value) {
                        val name =
                            AppInfoRepository.appInfoMapFlow.value[topAppIdFlow.value]?.name ?: topAppIdFlow.value
                        UiStrings.service_partially_disabled_detail(name)
                    } else {
                        UiStrings.automation_stopped
                    }
                Triple(title, text, defaultStatusNotification.uri)
            }
        } else if (!store.enableMatch) {
            Triple(title, UiStrings.rule_matching_pause, "gkd://page?tab=1")
        } else if (store.useCustomNotifText) {
            Triple(
                title,
                store.customNotifText.replaceNotificationTemplate(ruleSummary, count),
                defaultStatusNotification.uri
            )
        } else {
            Triple(title, ruleSummary.statusText(count), defaultStatusNotification.uri)
        }
    }

    init {
        useServicePresence(
            stateFlow = isRunning,
            name = UiStrings.persistent_notification,
            startToastDelayMillis = if (app.justStarted) 1000 else 0,
        )
        onCreated {
            if (!defaultStatusNotification.startForeground()) return@onCreated
            lifecycleScope.launch {
                combine(
                    A11yService.isRunning,
                    uiAutomationFlow,
                    storeFlow,
                    SubscriptionState.ruleSummaryFlow,
                    privilegeServiceStatusFlow,
                    a11yServiceEnabledFlow,
                    PermissionStates.writeSecureSettings.stateFlow,
                    PermissionStates.appOpsRestrictedFlow,
                    topAppIdFlow,
                    actionCountFlow.debounce(1000L.milliseconds),
                ) {
                    statusTriple()
                }.collect {
                    NotificationCatalog.status(
                        title = it.first,
                        text = it.second,
                        uri = it.third,
                    ).startForeground()
                }
            }
        }
    }

    companion object {
        val isRunning: StateFlow<Boolean>
            field = MutableStateFlow(false)

        // 开关偏好、自动启动、JobScheduler 校准原本是三个独立入口：每个都先读 storeFlow 再动手，
        // 交叉执行时会「刚关掉又被 autoStart 拉起来」，或者同一毫秒里 start 两次。
        // 用一把锁把这三件事串起来，谁先进锁谁先落库，后来者读到的就是新状态。
        internal val lifecycleLock = Any()

        /** 是否该保留兜底 Job。只看偏好与权限，不看服务此刻是否在跑。 */
        internal val shouldKeepBootWake
            get() = appRuntimeReady.isCompleted && !CrashRecovery.isRecoveryBlocked &&
                shouldKeepStatusServiceBootWake(
                    enabled = storeFlow.value.enableStatusService,
                    notificationPermissionGranted = PermissionStates.notification.updateAndGet(),
                    foregroundServicePermissionGranted = PermissionStates.foregroundServiceSpecialUse.updateAndGet(),
                )

        val needRestart get() = !isRunning.value && shouldKeepBootWake

        private fun start() = IntentUtils.startForegroundServiceByClass(StatusService::class)
        private fun stop() = IntentUtils.stopServiceByClass(StatusService::class)

        /** 开关的唯一入口：写偏好、起停服务、校准兜底 Job，三步在同一把锁内完成。 */
        internal fun setEnabled(enabled: Boolean) {
            synchronized(lifecycleLock) {
                AppStore.updateSettings { it.copy(enableStatusService = enabled) }
                try {
                    if (enabled) start() else stop()
                } finally {
                    reconcileStatusServiceBootWake(app)
                }
            }
        }

        private var lastAutoStart: Long? = null
        fun autoStart() {
            synchronized(lifecycleLock) {
                if (!needRestart) return
                val now = SystemClock.elapsedRealtime()
                if (lastAutoStart?.let { now - it < 1000 } == true) return
                // 需要已有服务或前台才能自主启动，否则报错 startForegroundService() not allowed due to mAllowStartForeground false
                start()
                lastAutoStart = now
            }
        }
    }
}

private val defaultStatusNotification by lazy { NotificationCatalog.status() }
