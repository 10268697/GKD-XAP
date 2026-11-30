package li.gkd.app.ui.app

import li.gkd.app.MainViewModel

import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import li.gkd.app.text.UiStrings
import li.gkd.app.priv.AutomationService
import li.gkd.app.priv.uiAutomationOccupiedFlow
import li.gkd.app.service.A11yService
import li.gkd.app.ui.PrivilegeServiceRoute
import li.gkd.app.ui.component.GkAlertDialog
import li.gkd.app.ui.component.GkTermsAcceptDialog
import li.gkd.app.util.ToastUtils.toast

@Composable
fun AppOverlayHost() {
    val mainVm = MainViewModel.requireCurrent()
    if (!mainVm.termsAcceptedFlow.collectAsStateWithLifecycle().value) {
        GkTermsAcceptDialog()
    } else {
        // Sheet
        mainVm.subsSheet.Render()

        // Dialog
        UiAutomationAlreadyRegisteredDlg()
        AccessRestrictedSettingsDlg()
        mainVm.dialogRequests.Render()
        mainVm.githubUpload.Render()
        mainVm.updateStatus?.UpgradeDialog()
        mainVm.subsLinkDialog.Render()
        mainVm.ruleGroupState.Render()
        mainVm.ruleControlDialog.Render()
        mainVm.textDialog.Render()
        mainVm.shareLog.Render()
    }
}

/**
 * 「去授权」提示的待处理请求。
 *
 * 原来用 `MutableStateFlow<Boolean>` 有两个洞：连续两次 `show()` 都赋 true 不产生新事件，
 * 而 `dismiss()` 赋 false 又可能把刚从别处进来的新请求一起抹掉。
 * 改成对象 + `compareAndSet`，保证一次请求只被消费一次，新请求一定会重新触发。
 */
private class AccessRestrictedSettingsRequest

private val accessRestrictedSettingsRequests = MutableStateFlow<AccessRestrictedSettingsRequest?>(null)

fun showAccessRestrictedSettingsDialog() {
    // 未处理时复用同一个对象（重复触发自然合并），处理完之后再触发会拿到新对象。
    accessRestrictedSettingsRequests.update { it ?: AccessRestrictedSettingsRequest() }
}

@Composable
private fun AccessRestrictedSettingsDlg() {
    val a11yRunning by A11yService.isRunning.collectAsStateWithLifecycle()
    val pendingRequest by accessRestrictedSettingsRequests.collectAsStateWithLifecycle()
    val request = pendingRequest
    val mainVm = MainViewModel.requireCurrent()
    val isPrivilegeServicePage = mainVm.topRoute is PrivilegeServiceRoute
    // 无障碍已经连上，或者人已经在权限页：这个提醒失去意义，就地回收。
    // 依赖项带上 request 本体 —— 换成 Boolean 位时，位没变就等于事件被吞掉。
    LaunchedEffect(request, isPrivilegeServicePage, a11yRunning) {
        if (request != null && (a11yRunning || isPrivilegeServicePage)) {
            val consumed = accessRestrictedSettingsRequests.compareAndSet(request, null)
            if (consumed && !a11yRunning) {
                toast(UiStrings.permission_reauthorize_to_unrestrict)
            }
        }
    }
    if (request != null && !isPrivilegeServicePage && !a11yRunning) {
        fun dismiss() = accessRestrictedSettingsRequests.compareAndSet(request, null)
        GkAlertDialog(
            title = {
                Text(text = UiStrings.permission_restricted)
            },
            text = {
                Text(text = UiStrings.restricted_settings_permission_description)
            },
            onDismissRequest = { dismiss() },
            confirmButton = {
                TextButton(
                    text = UiStrings.permission_go_grant,
                    onClick = {
                        if (dismiss()) mainVm.navigatePage(PrivilegeServiceRoute)
                    },
                )
            },
            dismissButton = {
                TextButton(
                    text = UiStrings.action_close,
                    onClick = { dismiss() },
                )
            },
        )
    }
}

@Composable
private fun UiAutomationAlreadyRegisteredDlg() {
    if (uiAutomationOccupiedFlow.collectAsStateWithLifecycle().value) {
        GkAlertDialog(
            onDismissRequest = {
                AutomationService.dismissOccupiedWarning()
            },
            title = { Text(text = UiStrings.startup_failed) },
            text = {
                Text(text = UiStrings.automation_service_occupied_description)
            },
            confirmButton = {
                TextButton(
                    text = UiStrings.action_understood,
                    onClick = {
                        AutomationService.dismissOccupiedWarning()
                    },
                )
            }
        )
    }
}
