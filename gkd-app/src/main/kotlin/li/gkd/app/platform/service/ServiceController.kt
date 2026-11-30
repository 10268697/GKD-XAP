package li.gkd.app.platform.service

import li.gkd.app.service.ActivityService
import li.gkd.app.service.ButtonService
import li.gkd.app.service.EventService
import li.gkd.app.service.HttpService
import li.gkd.app.service.StatusService

object ServiceController {
    fun setHttpEnabled(enabled: Boolean) = setEnabled(
        enabled = enabled,
        start = HttpService::start,
        stop = HttpService::stop,
    )

    fun setSnapshotButtonEnabled(enabled: Boolean) = setEnabled(
        enabled = enabled,
        start = ButtonService::start,
        stop = ButtonService::stop,
    )

    fun setActivityMonitorEnabled(enabled: Boolean) = setEnabled(
        enabled = enabled,
        start = ActivityService::start,
        stop = ActivityService::stop,
    )

    fun setEventMonitorEnabled(enabled: Boolean) = setEnabled(
        enabled = enabled,
        start = EventService::start,
        stop = EventService::stop,
    )

    // 状态服务的开关必须同时落库并校准兜底 Job，这三步要原子，交给 StatusService 自己串行。
    fun setStatusEnabled(enabled: Boolean) = StatusService.setEnabled(enabled)

    private fun setEnabled(
        enabled: Boolean,
        start: () -> Unit,
        stop: () -> Unit,
    ) {
        if (enabled) start() else stop()
    }
}
