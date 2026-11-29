package li.gkd.app.ui.app

import li.gkd.app.MainViewModel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import li.gkd.app.ui.style.AppTheme
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold

@Composable
fun AppRoot() {
    val mainVm = MainViewModel.requireCurrent()
    AppTheme {
        // 这一层 Scaffold 只做两件事：当 miuix 弹层的宿主，并作为最底层背景。
        //
        // 为什么需要它：miuix 的 `DialogLayout`（`GlassBottomSheet` 的上游）自己不渲染，
        // 只把状态推进 CompositionLocal 里的 `LocalDialogStates`，真正绘制的是
        // `MiuixScaffold` 的 `popupHost`（`MiuixPopupHost`）。此前 `AppOverlayHost` 的祖先里
        // 没有任何 `MiuixScaffold`，`LocalDialogStates` 落到默认的空列表上，状态写进去了却
        // 没人渲染 —— 订阅详情/规则设置/快照操作这些弹层点了毫无反应，且不报错不崩溃。
        //
        // 为什么必须包在最外层、不能只包 `AppOverlayHost`：`Scaffold` 内部是
        // `Surface(color = containerColor)`，`Surface` 会吃掉全屏指针事件。若把
        // `MainNavigation` 留在 Scaffold 外面，它就被这块 Surface 盖住，整个界面点不动。
        // 包成父子关系后，Surface 在最底层当背景，页面在它之内（绘制与命中都在其上），
        // 而 `popupHost` 由 `ScaffoldLayout` 排在 content 之后绘制，弹层自然浮在页面之上。
        //
        // `containerColor` 必须显式给 `Color.Transparent`：默认值是
        // `MiuixTheme.colorScheme.surface`，会把整屏刷成不透明底色。insets 也清零，
        // 避免给 content 额外塞 padding。
        MiuixScaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                MainNavigation()
                AppOverlayHost()
                mainVm.permissionRequests.Render(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(1f),
                )
            }
        }
    }
}
