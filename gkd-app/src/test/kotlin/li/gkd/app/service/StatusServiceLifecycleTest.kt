package li.gkd.app.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusServiceLifecycleTest {
    /**
     * 兜底 Job 的去留只看「偏好 + 权限」，不看服务此刻是否在跑。
     * 反过来写（把 isRunning 也算进来）就会出现：服务掉线 → 判定不需要 Job → cancel，
     * 于是再也没有东西把它拉起来。
     */
    @Test
    fun bootWakeRetentionDependsOnSettingsNotCurrentServiceRunningState() {
        assertTrue(shouldKeepStatusServiceBootWake(true, true, true))
        assertFalse(shouldKeepStatusServiceBootWake(false, true, true))
        assertFalse(shouldKeepStatusServiceBootWake(true, false, true))
        assertFalse(shouldKeepStatusServiceBootWake(true, true, false))
    }
}
