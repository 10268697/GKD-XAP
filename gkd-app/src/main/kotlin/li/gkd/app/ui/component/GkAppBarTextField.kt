package li.gkd.app.ui.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import li.gkd.app.ui.style.GkUi
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun GkAppBarTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val textStyle = MiuixTheme.textStyles.title3.copy(color = LocalContentColor.current)
    val state = rememberSyncedTextFieldState(value) { onValueChange(it.replace("\n", "")) }
    val keyboardAction = remember(keyboardActions) { keyboardActions.toKeyboardActionHandler() }

    // The old TextFieldValue variant started with the caret at the end. TextFieldState keeps
    // selection across external updates on its own; only the initial placement needs restoring.
    LaunchedEffect(Unit) {
        if (state.text.isNotEmpty()) state.edit { placeCursorAtEnd() }
    }

    GkTextFieldSelection {
        BasicTextField(
            state = state,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = GkUi.MinTouchTarget)
                .semantics { contentDescription = hint },
            textStyle = textStyle,
            cursorBrush = SolidColor(MiuixTheme.colorScheme.primary),
            keyboardOptions = keyboardOptions,
            onKeyboardAction = keyboardAction,
            interactionSource = interactionSource,
            lineLimits = TextFieldLineLimits.SingleLine,
            decorator = TextFieldDecorator { innerTextField ->
                // No Material indicator or container: the surrounding Miuix app bar is the chrome.
                Box(
                    modifier = Modifier.padding(bottom = 4.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (state.text.isEmpty()) {
                        Text(
                            text = hint,
                            style = textStyle,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}
