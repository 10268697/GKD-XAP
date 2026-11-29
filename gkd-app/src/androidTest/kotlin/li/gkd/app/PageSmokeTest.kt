package li.gkd.app

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import li.gkd.app.data.settings.AiConfig
import li.gkd.app.feature.log.A11yEventLogRoute
import li.gkd.app.feature.log.ActivityLogRoute
import li.gkd.app.feature.settings.AboutRoute
import li.gkd.app.feature.settings.AdvancedPageRoute
import li.gkd.app.feature.settings.WorkModeRoute
import li.gkd.app.feature.settings.ai.AiHelpPageRoute
import li.gkd.app.feature.settings.ai.AiProviderDetailRoute
import li.gkd.app.feature.settings.ai.AiProvidersPageRoute
import li.gkd.app.feature.snapshot.SnapshotPageRoute
import li.gkd.app.feature.snapshot.SnapshotSettingsRoute
import li.gkd.app.store.AppStore
import li.gkd.app.ui.CrashReportRoute
import li.gkd.app.ui.EditBlockAppListRoute
import li.gkd.app.ui.PrivilegeServiceRoute
import li.gkd.app.ui.home.ActionToastRoute
import li.gkd.app.ui.home.HomeRoute
import li.gkd.app.ui.home.NotificationTextRoute
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import top.yukonga.miuix.kmp.nav.core.NavKey

/**
 * 逐页冒烟测试：把每个路由都真实渲染一次，确认没有页面在绘制时把进程干掉。
 *
 * 为什么放在 androidTest 而不是 src/test：v1.5.10 那次闪退是 LayerBackdrop 的显示列表
 * 自己画自己导致的**原生栈溢出**。src/test 下的 Robolectric 跑在 LEGACY graphics 上，
 * drawLayer 是空实现，永远复现不了；只有真实 RenderThread 录制/回放才会踩到。
 *
 * 为什么不用 `createAndroidComposeRule`：这里不需要语义树——页面靠 Activity 自身的
 * choreographer 驱动渲染，测试只负责切路由和等帧。而 Compose rule 会给 Activity 套一层
 * 严格收尾的 ActivityScenario，MainActivity 在首帧把 `intent` 置空、以及该 Activity 的
 * 实例更替，都会让 ActivityScenario 收不到 lifecycle，最终以「测试主体全过、teardown 超时」
 * 的形式误报。裸 ActivityScenario 可以自己决定收尾失败要不要吞掉。
 *
 * 断言只有两条：路由确实切过去了（导航没被吞）+ 主线程还能响应（没卡死/没崩）。
 * 不比对任何文案或布局，所以改版式、改文案都不会让这个测试失效。
 */
@RunWith(AndroidJUnit4::class)
class PageSmokeTest {

    private lateinit var scenario: ActivityScenario<MainActivity>

    /** 不需要参数就能打开的路由。带参数的页面单独处理，避免假数据制造噪声。 */
    private val plainRoutes = listOf<NavKey>(
        HomeRoute,
        AiProvidersPageRoute,
        AiHelpPageRoute,
        AboutRoute,
        AdvancedPageRoute,
        WorkModeRoute,
        SnapshotPageRoute,
        SnapshotSettingsRoute,
        ActivityLogRoute,
        A11yEventLogRoute,
        ActionToastRoute,
        NotificationTextRoute,
        CrashReportRoute,
        EditBlockAppListRoute,
        PrivilegeServiceRoute,
    )

    @Before
    fun launchApp() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        awaitAppReady()
        dismissTerms()
    }

    /**
     * Activity 自己会走完 DESTROYED（logcat 有 `Lifecycle status change … DESTROYED`），
     * 但 ActivityScenario 对它的实例跟踪并不可靠。收尾失败不该掩盖测试主体得出的结论，
     * 所以这里只保证 finish 被调用，不让 close() 的等待超时把绿灯判成红。
     */
    @After
    fun closeApp() {
        runCatching { scenario.close() }
    }

    @Test
    fun everyPlainRouteOpens() {
        openAll(plainRoutes)
    }

    /**
     * 有参数的页面：先播种一条 AI 服务商，再看详情页。
     *
     * 必须真的塞数据：provider 为空时页面走 isNew 分支，「配置 / 模型」页签根本不渲染，
     * 也就碰不到 v1.5.10 那个 backdrop 递归。
     */
    @Test
    fun aiProviderDetailWithDataOpens() {
        seedAiProvider()
        openAll(listOf(AiProviderDetailRoute(id = SeedProviderId, protocol = "openai")))
    }

    /**
     * MainActivity 要等 appRuntimeReady 完成才 initializeRuntime()，之后才 registerCurrent()。
     * 在那之前碰 Compose 树会拿到未注册的 MainViewModel，所以用 requireCurrent() 是否成功
     * 作为「运行时就绪」的信号。
     */
    private fun awaitAppReady() {
        val deadline = System.currentTimeMillis() + StartupTimeoutMillis
        while (System.currentTimeMillis() < deadline) {
            if (runCatching { MainViewModel.requireCurrent() }.isSuccess) return
            Thread.sleep(PollIntervalMillis)
        }
        error("应用启动超时：${StartupTimeoutMillis}ms 内 appRuntimeReady 没有完成")
    }

    /**
     * AppOverlayHost 在 termsAcceptedFlow 为 false 时只渲染条款弹窗，其余弹层全被挡住。
     * stepDataList 有两页，lastIndex = 1：第一次推进到第二页，第二次才置为已接受。
     */
    private fun dismissTerms() {
        repeat(2) {
            scenario.onActivity { it.mainVm.acceptTermsStep(1) }
            settle()
        }
    }

    private fun openAll(routes: List<NavKey>) {
        routes.forEach { route ->
            // replaced = true：只替换栈顶而不累积返回栈，省掉 popPage 的节流等待。
            scenario.onActivity { it.mainVm.navigatePage(route, replaced = true) }
            settle()
            // 在主线程读栈顶并断言：既验证路由切过去了，也顺带证明主线程没被绘制拖死。
            scenario.onActivity { activity ->
                assertEquals("导航没有生效：$route", route, activity.mainVm.topRoute)
            }
        }
    }

    private fun seedAiProvider() {
        AppStore.updateSettings { settings ->
            // transform 要求幂等（备份恢复时可能被执行两次），所以先剔除同 id 再加。
            settings.copy(
                aiProviders = settings.aiProviders.filterNot { it.id == SeedProviderId } +
                    AiConfig(
                        id = SeedProviderId,
                        name = "冒烟测试",
                        protocol = "openai",
                        apiUrl = "http://127.0.0.1:1/v1",
                        model = "smoke",
                    ),
            )
        }
        settle()
    }

    /**
     * 不能用 Compose 的 waitForIdle：底栏液态玻璃和顶栏模糊都有常驻动画，idle 永远不会到达。
     * 固定等一帧多一点，够首帧和 backdrop 录制完成。
     */
    private fun settle() {
        Thread.sleep(FrameSettleMillis)
    }

    private companion object {
        const val SeedProviderId = "smoke-test-provider"
        const val FrameSettleMillis = 500L
        const val PollIntervalMillis = 200L
        const val StartupTimeoutMillis = 60_000L
    }
}
