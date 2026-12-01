package li.gkd.app.ui.component

import androidx.compose.runtime.Composable

/** Kept as a source-compatible alias; no second visual design for settings. */
@Composable
fun SettingItem(
    title: String,
    subtitle: String? = null,
    suffix: String? = null,
    suffixUnderline: Boolean = false,
    onSuffixClick: (() -> Unit)? = null,
    imageVector: GkIconSource? = PerfIcon.KeyboardArrowRight,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
) = GkSettingItem(title, subtitle, suffix, suffixUnderline, onSuffixClick,
    imageVector, onClick, onClickLabel)
