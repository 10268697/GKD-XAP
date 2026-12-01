package li.gkd.app.ui.component

import li.gkd.app.text.UiStrings
import li.gkd.app.ui.icon.SymbolSettings
import li.gkd.app.ui.icon.SymbolHomeScreen
import li.gkd.app.ui.icon.SymbolListView
import li.gkd.app.ui.icon.SymbolGridView
import li.gkd.app.ui.icon.SymbolClose1
import li.gkd.app.ui.icon.SymbolBack
import li.gkd.app.ui.icon.SymbolLock
import androidx.compose.animation.core.tween
import li.songe.morph.compose.AnimatedMorphIcon
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Blocklist
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.ExpandLess
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore1
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.Forward
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.Help
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.Image
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Layers
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.ListView
import top.yukonga.miuix.kmp.icon.symbol.Months
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Photos
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.Promotions
import top.yukonga.miuix.kmp.icon.symbol.Recent
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Remove1
import top.yukonga.miuix.kmp.icon.symbol.Rename
import top.yukonga.miuix.kmp.icon.symbol.Report
import top.yukonga.miuix.kmp.icon.symbol.Scan
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.SelectAll
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.Sort1
import top.yukonga.miuix.kmp.icon.symbol.Timer
import top.yukonga.miuix.kmp.icon.symbol.Translate
import top.yukonga.miuix.kmp.icon.symbol.Replace
import top.yukonga.miuix.kmp.icon.symbol.Ai
import top.yukonga.miuix.kmp.icon.symbol.AuthenticityCheck
import top.yukonga.miuix.kmp.icon.symbol.DisplayBrightness
import top.yukonga.miuix.kmp.icon.symbol.ExpandList
import top.yukonga.miuix.kmp.icon.symbol.MemoryFunction
import top.yukonga.miuix.kmp.icon.symbol.Notifications
import top.yukonga.miuix.kmp.icon.symbol.OpenWithOtherApp
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.icon.symbol.ThemeCategories
import top.yukonga.miuix.kmp.icon.symbol.Document
import top.yukonga.miuix.kmp.icon.symbol.Rocket
import top.yukonga.miuix.kmp.icon.symbol.Prohibit
import top.yukonga.miuix.kmp.icon.symbol.Calories
import top.yukonga.miuix.kmp.icon.symbol.MindMap
import top.yukonga.miuix.kmp.icon.symbol.Pause
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.glass.GlassIconButton
import li.gkd.app.ui.share.LocalGkGlassTopBar
import li.gkd.app.ui.share.LocalLayerBackdrop
import top.yukonga.miuix.kmp.theme.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Unified icon type bridging legacy ImageVector glyphs and miuix 0.9.5-rc03 variable symbols. */
sealed interface GkIconSource {
    data class Vector(val imageVector: ImageVector) : GkIconSource
    data class Symbol(val symbol: VariableSymbol) : GkIconSource
}

fun ImageVector.asGkIconSource(): GkIconSource = GkIconSource.Vector(this)
fun VariableSymbol.asGkIconSource(): GkIconSource = GkIconSource.Symbol(this)

/** Only Vector sources can be morphed; Symbol sources fall back to a static draw. */
fun GkIconSource.asImageVectorOrNull(): ImageVector? = (this as? GkIconSource.Vector)?.imageVector

@Composable
fun GkIcon(
    imageVector: GkIconSource,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = getIconDefaultDesc(imageVector),
    animateMorph: Boolean = false,
) {
    when (imageVector) {
        is GkIconSource.Symbol -> Icon(
            painter = rememberSymbolPainter(imageVector.symbol),
            modifier = modifier,
            contentDescription = contentDescription,
            tint = tint,
        )
        is GkIconSource.Vector -> {
            val vector = imageVector.imageVector
            if (animateMorph) {
                AnimatedMorphIcon(
                    imageVector = vector,
                    modifier = modifier,
                    contentDescription = contentDescription,
                    tint = tint,
                    animationSpec = tween(300),
                )
            } else {
                Icon(
                    imageVector = vector,
                    modifier = modifier,
                    contentDescription = contentDescription,
                    tint = tint,
                )
            }
        }
    }
}

@Composable
fun GkIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = getIconDefaultDesc(imageVector),
    animateMorph: Boolean = false,
) = GkIcon(
    imageVector = imageVector.asGkIconSource(),
    modifier = modifier,
    tint = tint,
    contentDescription = contentDescription,
    animateMorph = animateMorph,
)

/** Material-free colors for [GkIconButton], including explicit disabled-state colors. */
@Immutable
data class GkIconButtonColors(
    val containerColor: Color,
    val contentColor: Color,
    val disabledContainerColor: Color,
    val disabledContentColor: Color,
)

object GkIconButtonDefaults {
    // Miuix defaults to 40.dp; keep the existing toolbar/copy buttons' 48.dp touch targets.
    val MinTouchTargetSize = 48.dp

    /** Named color arguments intentionally match the former Material icon-button factory. */
    @Composable
    fun iconButtonColors(
        containerColor: Color = Color.Transparent,
        contentColor: Color = defaultIconTint(),
        disabledContainerColor: Color = containerColor,
        disabledContentColor: Color = contentColor.copy(alpha = contentColor.alpha * 0.38f),
    ): GkIconButtonColors = GkIconButtonColors(
        containerColor = containerColor,
        contentColor = contentColor,
        disabledContainerColor = disabledContainerColor,
        disabledContentColor = disabledContentColor,
    )
}

@Composable
private fun GkIconButtonShell(
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    colors: GkIconButtonColors,
    onClickLabel: String?,
    icon: @Composable (tint: Color) -> Unit,
) = GkTooltipIconButtonBox(
    contentDescription = contentDescription,
) {
    // 玻璃顶栏内用官方的玻璃底座，按钮材质和顶栏一致；页面其他位置仍是透明的 48dp 点击区。
    if (enabled && LocalGkGlassTopBar.current) {
        GlassIconButton(
            onClick = onClick,
            modifier = modifier.semantics(mergeDescendants = true) {
                role = Role.Button
                if (onClickLabel != null) {
                    this.onClick(label = onClickLabel, action = null)
                }
            },
            backdrop = LocalLayerBackdrop.current,
            size = GkIconButtonDefaults.MinTouchTargetSize,
        ) {
            icon(colors.contentColor)
        }
    } else {
        IconButton(
            modifier = modifier.semantics(mergeDescendants = true) {
                // Miuix 0.9.4 omits clickable semantics entirely when disabled.
                role = Role.Button
                if (!enabled) disabled()
                if (onClickLabel != null) {
                    this.onClick(label = onClickLabel, action = null)
                }
            },
            enabled = enabled,
            onClick = onClick,
            backgroundColor = if (enabled) colors.containerColor else colors.disabledContainerColor,
            minWidth = GkIconButtonDefaults.MinTouchTargetSize,
            minHeight = GkIconButtonDefaults.MinTouchTargetSize,
        ) {
            icon(if (enabled) colors.contentColor else colors.disabledContentColor)
        }
    }
}

@Composable
fun GkIconButton(
    imageVector: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: GkIconButtonColors = GkIconButtonDefaults.iconButtonColors(),
    contentDescription: String? = getIconDefaultDesc(imageVector),
    onClickLabel: String? = null,
    animateMorph: Boolean = false,
) = GkIconButtonShell(
    contentDescription = contentDescription,
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    colors = colors,
    onClickLabel = onClickLabel,
) { tint ->
    GkIcon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        animateMorph = animateMorph,
    )
}

@Composable
fun GkIconButton(
    imageVector: GkIconSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: GkIconButtonColors = GkIconButtonDefaults.iconButtonColors(),
    contentDescription: String? = getIconDefaultDesc(imageVector),
    onClickLabel: String? = null,
    animateMorph: Boolean = false,
) = GkIconButtonShell(
    contentDescription = contentDescription,
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    colors = colors,
    onClickLabel = onClickLabel,
) { tint ->
    GkIcon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        animateMorph = animateMorph,
    )
}

fun getIconDefaultDesc(imageVector: ImageVector): String? =
    getIconDefaultDesc(imageVector.asGkIconSource())

fun getIconDefaultDesc(imageVector: GkIconSource): String? = when (imageVector) {
    GkIcons.Add -> UiStrings.action_add
    GkIcons.Edit -> UiStrings.action_edit
    GkIcons.Delete -> UiStrings.action_delete
    GkIcons.Share -> UiStrings.action_share
    GkIcons.Settings -> UiStrings.settings_title
    GkIcons.Close -> UiStrings.action_close
    GkIcons.ArrowBack -> UiStrings.action_back
    GkIcons.HelpOutline -> UiStrings.help_title
    GkIcons.ToggleOff -> UiStrings.action_close
    GkIcons.ToggleOn -> UiStrings.action_turn_on
    GkIcons.History -> UiStrings.history_title
    GkIcons.Sort -> UiStrings.sort_filter
    GkIcons.OpenInNew -> UiStrings.open_new_page
    GkIcons.ContentCopy -> UiStrings.text_copy
    GkIcons.MoreVert -> UiStrings.more_actions
    else -> null
}

/**
 * Single facade for all app icons.
 *
 * miuix 0.9.5-rc03 replaced its ImageVector families with variable symbols. Entries backed by
 * MiuixIcons.Symbol are VariableSymbol; domain glyphs and a few icons that need ImageVector for
 * morphing or a typed call site stay as ImageVector. Call sites keep the `imageVector =` name.
 */
object GkIcons {
    val Search: GkIconSource get() = MiuixIcons.Symbol.Search.asGkIconSource()
    val SelectAll: GkIconSource get() = MiuixIcons.Symbol.SelectAll.asGkIconSource()
    val InvertSelection: GkIconSource get() = MiuixIcons.Symbol.Replace.asGkIconSource()
    val Filter: GkIconSource get() = MiuixIcons.Symbol.Filter.asGkIconSource()
    val PlayArrow: GkIconSource get() = MiuixIcons.Symbol.Play.asGkIconSource()
    val Link: GkIconSource get() = MiuixIcons.Symbol.Link.asGkIconSource()
    val CheckCircle: GkIconSource get() = MiuixIcons.Symbol.Ok.asGkIconSource()
    val RemoveCircleOutline: GkIconSource get() = MiuixIcons.Symbol.Remove1.asGkIconSource()
    val StackedDocuments: GkIconSource get() = MiuixIcons.Symbol.Document.asGkIconSource()
    val Tune: GkIconSource get() = MiuixIcons.Symbol.Tune.asGkIconSource()
    val FlashOn: GkIconSource get() = MiuixIcons.Symbol.Rocket.asGkIconSource()
    val FlashOff: GkIconSource get() = MiuixIcons.Symbol.Prohibit.asGkIconSource()
    val Block: GkIconSource get() = MiuixIcons.Symbol.Blocklist.asGkIconSource()
    val History: GkIconSource get() = MiuixIcons.Symbol.Recent.asGkIconSource()
    val Schedule: GkIconSource get() = MiuixIcons.Symbol.Timer.asGkIconSource()
    val CollapseContent: GkIconSource get() = MiuixIcons.Symbol.ExpandLess.asGkIconSource()
    val ExpandContent: GkIconSource get() = MiuixIcons.Symbol.ExpandMore1.asGkIconSource()
    val Sort: GkIconSource get() = MiuixIcons.Symbol.Sort1.asGkIconSource()
    val Add: GkIconSource get() = MiuixIcons.Symbol.Add.asGkIconSource()
    val KeyboardArrowRight: GkIconSource get() = MiuixIcons.Symbol.ChevronForward.asGkIconSource()
    val ContentCopy: GkIconSource get() = MiuixIcons.Symbol.Copy.asGkIconSource()
    val MoreVert: GkIconSource get() = MiuixIcons.Symbol.More.asGkIconSource()
    // Baked symbol ImageVector: morphs in GkBackCloseIcon.
    val ArrowBack: GkIconSource get() = SymbolBack.asGkIconSource()
    val Android: GkIconSource get() = MiuixIcons.Symbol.Calories.asGkIconSource()
    val Edit: GkIconSource get() = MiuixIcons.Symbol.Edit.asGkIconSource()
    val Share: GkIconSource get() = MiuixIcons.Symbol.Share.asGkIconSource()
    val Delete: GkIconSource get() = MiuixIcons.Symbol.Delete.asGkIconSource()
    // Baked symbol ImageVector: used by AnimatedMorphIcon.
    val Close: GkIconSource get() = SymbolClose1.asGkIconSource()
    val OpenInNew: GkIconSource get() = MiuixIcons.Symbol.OpenWithOtherApp.asGkIconSource()
    // Kept as ImageVector: miuix navigation APIs require ImageVector.
    val Settings: GkIconSource get() = SymbolSettings.asGkIconSource()
    val Home: GkIconSource get() = SymbolHomeScreen.asGkIconSource()
    val FormatListBulleted: GkIconSource get() = SymbolListView.asGkIconSource()
    val CalendarMonth: GkIconSource get() = MiuixIcons.Symbol.Months.asGkIconSource()
    val Apps: GkIconSource get() = SymbolGridView.asGkIconSource()
    val Info: GkIconSource get() = MiuixIcons.Symbol.Info.asGkIconSource()
    val Flowchart: GkIconSource get() = MiuixIcons.Symbol.MindMap.asGkIconSource()
    val ToggleOff: GkIconSource get() = MiuixIcons.Symbol.Pause.asGkIconSource()
    val ToggleOn: GkIconSource get() = MiuixIcons.Symbol.Play.asGkIconSource()
    val HelpOutline: GkIconSource get() = MiuixIcons.Symbol.Help.asGkIconSource()
    val ArrowForward: GkIconSource get() = MiuixIcons.Symbol.Forward.asGkIconSource()
    val Image: GkIconSource get() = MiuixIcons.Symbol.Image.asGkIconSource()
    val AddPhotoAlternate: GkIconSource get() = MiuixIcons.Symbol.Photos.asGkIconSource()
    val WarningAmber: GkIconSource get() = MiuixIcons.Symbol.Report.asGkIconSource()
    val RocketLaunch: GkIconSource get() = MiuixIcons.Symbol.Promotions.asGkIconSource()
    val CenterFocusWeak: GkIconSource get() = MiuixIcons.Symbol.Scan.asGkIconSource()
    val AutoMode: GkIconSource get() = MiuixIcons.Symbol.Ai.asGkIconSource()
    val BrightnessAuto: GkIconSource get() = MiuixIcons.Symbol.DisplayBrightness.asGkIconSource()
    val LightMode: GkIconSource get() = MiuixIcons.Symbol.ThemeCategories.asGkIconSource()
    val DarkMode: GkIconSource get() = MiuixIcons.Symbol.Theme.asGkIconSource()
    val VerifiedUser: GkIconSource get() = MiuixIcons.Symbol.AuthenticityCheck.asGkIconSource()
    val Autorenew: GkIconSource get() = MiuixIcons.Symbol.Refresh.asGkIconSource()
    val UnfoldMore: GkIconSource get() = MiuixIcons.Symbol.ExpandList.asGkIconSource()
    val ExpandLess: GkIconSource get() = MiuixIcons.Symbol.ExpandLess.asGkIconSource()
    val ExpandMore: GkIconSource get() = MiuixIcons.Symbol.ExpandMore1.asGkIconSource()
    val Memory: GkIconSource get() = MiuixIcons.Symbol.MemoryFunction.asGkIconSource()
    val Notifications: GkIconSource get() = MiuixIcons.Symbol.Notifications.asGkIconSource()
    val Layers: GkIconSource get() = MiuixIcons.Symbol.Layers.asGkIconSource()
    // Baked symbol ImageVector: morphs into LockOpenRight.
    val Lock: GkIconSource get() = SymbolLock.asGkIconSource()
    val Title: GkIconSource get() = MiuixIcons.Symbol.Rename.asGkIconSource()
    val TextFields: GkIconSource get() = MiuixIcons.Symbol.Translate.asGkIconSource()
    val ArrowDownward: GkIconSource get() = MiuixIcons.Symbol.Download.asGkIconSource()
    val Check: GkIconSource get() = MiuixIcons.Symbol.Ok.asGkIconSource()
}

/** 跟随明暗主题的默认图标色：优先 LocalContentColor，否则 MIUIX onSurface */
@Composable
fun defaultIconTint(): Color {
    val local = LocalContentColor.current
    return if (local == Color.Unspecified) {
        top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface
    } else {
        local
    }
}
