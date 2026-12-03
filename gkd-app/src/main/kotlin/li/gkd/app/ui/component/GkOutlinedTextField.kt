package li.gkd.app.ui.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import li.gkd.app.text.UiStrings
import li.gkd.app.ui.style.GkUi
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldColors
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Native Miuix input with a persistent label and an independent placeholder/supporting row. */
@Composable
internal fun GkFormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    labelMaxLines: Int = Int.MAX_VALUE,
    labelOverflow: TextOverflow = TextOverflow.Clip,
    placeholder: String = "",
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String = UiStrings.error_label,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    supportingText: @Composable (() -> Unit)? = null,
) {
    val colors = MiuixTheme.colorScheme
    val state = rememberSyncedTextFieldState(value, onValueChange)
    val lineLimits = rememberLineLimits(singleLine, minLines, maxLines)
    val keyboardAction = remember(keyboardActions) { keyboardActions.toKeyboardActionHandler() }
    GkTextFieldSelection {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (label != null) {
                Text(
                    text = label,
                    // The editable node below owns the accessible label, not a separate sibling.
                    modifier = Modifier.clearAndSetSemantics {},
                    style = MiuixTheme.textStyles.footnote1,
                    maxLines = labelMaxLines,
                    overflow = labelOverflow,
                    color = when {
                        !enabled -> colors.disabledOnSurface
                        isError -> colors.error
                        else -> colors.onSurfaceVariantSummary
                    },
                )
            }
            Box {
                TextField(
                    state = state,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            if (label != null) contentDescription = label
                            if (isError) error(errorMessage)
                        },
                    label = placeholder,
                    useLabelAsPlaceholder = true,
                    enabled = enabled,
                    textStyle = MiuixTheme.textStyles.main.copy(
                        color = if (enabled) colors.onSurface else colors.disabledOnSurface,
                    ),
                    colors = TextFieldDefaults.textFieldColors(
                        labelColor = when {
                            !enabled -> colors.disabledOnSurface
                            isError -> colors.error
                            else -> colors.onSurfaceVariantSummary
                        },
                        borderColor = if (isError) colors.error else colors.primary,
                    ),
                    keyboardOptions = keyboardOptions,
                    onKeyboardAction = keyboardAction,
                    lineLimits = lineLimits,
                )
                if (isError) {
                    // Native Miuix only outlines a focused field. Draw validation above its
                    // background as well, without intercepting gestures or changing its size.
                    Box(
                        modifier = Modifier.matchParentSize().squircleBorder(
                            width = 1.dp,
                            color = colors.error,
                            cornerRadius = TextFieldDefaults.CornerRadius,
                        ),
                    )
                }
            }
            if (supportingText != null) {
                CompositionLocalProvider(
                    LocalContentColor provides when {
                        !enabled -> colors.disabledOnSurface
                        isError -> colors.error
                        else -> colors.onSurfaceVariantSummary
                    },
                ) {
                    supportingText()
                }
            }
        }
    }
}

/**
 * Slot-compatible input for existing callers that need composable labels/placeholders.
 * Miuix 0.9.4 accepts only String labels, so retain Foundation editing/decoration here rather
 * than losing those slots or retaining Material's field defaults. New forms use [GkFormTextField].
 */
@Composable
fun GkOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
    colors: TextFieldColors = TextFieldDefaults.textFieldColors(),
    contentPadding: PaddingValues = PaddingValues(GkUi.ContentPadding),
) {
    val interactions = interactionSource ?: remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val scheme = MiuixTheme.colorScheme
    val contentColor = if (enabled) scheme.onSurface else scheme.disabledOnSurface
    val hasFocus = enabled && focused
    val accentColor = if (isError) scheme.error else colors.borderColor
    val secondaryContentColor = when {
        !enabled -> scheme.disabledOnSurface
        isError -> scheme.error
        else -> colors.labelColor
    }
    val state = rememberSyncedTextFieldState(value, onValueChange)
    val lineLimits = rememberLineLimits(singleLine, minLines, maxLines)
    val keyboardAction = remember(keyboardActions) { keyboardActions.toKeyboardActionHandler() }
    val outputTransformation = remember(visualTransformation) { visualTransformation.toOutputTransformation() }
    GkTextFieldSelection {
        BasicTextField(
            state = state,
            modifier = modifier.semantics { if (isError) error(UiStrings.error_label) },
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle.copy(
                color = if (enabled) textStyle.color.takeOrElse { contentColor } else contentColor,
            ),
            cursorBrush = SolidColor(accentColor),
            outputTransformation = outputTransformation,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = keyboardAction,
            lineLimits = lineLimits,
            interactionSource = interactions,
            decorator = TextFieldDecorator { innerTextField ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (label != null) {
                        CompositionLocalProvider(LocalContentColor provides secondaryContentColor) {
                            label()
                        }
                    }
                    Row(
                        modifier = Modifier
                            .heightIn(min = GkUi.MinTouchTarget)
                            .squircleBackground(
                                if (enabled) colors.backgroundColor else colors.backgroundColor.copy(alpha = 0.55f),
                                cornerRadius,
                            )
                            .squircleBorder(
                                width = if (hasFocus) 2.dp else if (isError) 1.dp else 0.dp,
                                color = accentColor,
                                cornerRadius = cornerRadius,
                            )
                            .padding(contentPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CompositionLocalProvider(LocalContentColor provides secondaryContentColor) {
                            leadingIcon?.invoke()
                            prefix?.invoke()
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopStart) {
                                if (state.text.isEmpty() && placeholder != null) {
                                    placeholder()
                                }
                                innerTextField()
                            }
                            suffix?.invoke()
                            trailingIcon?.invoke()
                        }
                    }
                    if (supportingText != null) {
                        CompositionLocalProvider(
                            LocalContentColor provides if (isError) scheme.error else secondaryContentColor,
                        ) {
                            supportingText()
                        }
                    }
                }
            },
        )
    }
}

/** Keep Foundation and native Miuix inputs on the same theme-aware selection palette. */
@Composable
internal fun GkTextFieldSelection(content: @Composable () -> Unit) {
    val primary = MiuixTheme.colorScheme.primary
    val selectionColors = remember(primary) {
        TextSelectionColors(handleColor = primary, backgroundColor = primary.copy(alpha = 0.4f))
    }
    CompositionLocalProvider(LocalTextSelectionColors provides selectionColors, content = content)
}
