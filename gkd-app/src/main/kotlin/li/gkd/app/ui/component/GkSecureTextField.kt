package li.gkd.app.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Password input with the same Miuix chrome as [top.yukonga.miuix.kmp.basic.TextField], backed by
 * Foundation's state-based `BasicSecureTextField`.
 *
 * Miuix ships no secure variant: its [top.yukonga.miuix.kmp.basic.TextField] only wraps the plain
 * `BasicTextField`, and password masking is a security feature of `BasicSecureTextField` (input-level
 * obfuscation, no cut/copy, platform visibility settings) that `OutputTransformation` cannot replace.
 * This wrapper supplies the Miuix decoration while keeping that secure core.
 *
 * [passwordVisible] toggles [TextObfuscationMode.Visible]/[TextObfuscationMode.Hidden] natively - the
 * caller's reveal button no longer needs a `VisualTransformation`.
 */
@Composable
internal fun GkSecureTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    passwordVisible: Boolean = false,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val scheme = MiuixTheme.colorScheme
    val colors = TextFieldDefaults.textFieldColors()

    val borderWidth by animateDpAsState(if (focused) 2.dp else 0.dp)
    val borderColor by animateColorAsState(if (focused) colors.borderColor else colors.backgroundColor)
    val insideMargin: DpSize = TextFieldDefaults.InsideMargin
    val radius = TextFieldDefaults.CornerRadius

    GkTextFieldSelection {
        BasicSecureTextField(
            state = state,
            modifier = modifier,
            enabled = enabled,
            textStyle = textStyle.copy(color = if (enabled) scheme.onSurface else scheme.disabledOnSurface),
            cursorBrush = SolidColor(colors.borderColor),
            keyboardOptions = keyboardOptions,
            interactionSource = interactionSource,
            textObfuscationMode = if (passwordVisible) {
                TextObfuscationMode.Visible
            } else {
                TextObfuscationMode.Hidden
            },
            decorator = TextFieldDecorator { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .squircleBackground(
                            if (enabled) colors.backgroundColor else colors.backgroundColor.copy(alpha = 0.55f),
                            radius,
                        )
                        .squircleBorder(
                            width = borderWidth,
                            color = borderColor,
                            cornerRadius = radius,
                        ),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = insideMargin.height),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.weight(1f).padding(horizontal = insideMargin.width),
                            contentAlignment = Alignment.TopStart,
                        ) {
                            if (state.text.isEmpty() && label.isNotEmpty()) {
                                Text(
                                    text = label,
                                    style = MiuixTheme.textStyles.main,
                                    color = colors.labelColor,
                                )
                            }
                            innerTextField()
                        }
                    }
                }
            },
        )
    }
}
