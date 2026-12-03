package li.gkd.app.ui.component

import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.ArrayDeque

/**
 * Bridges an immutable `value`/`onValueChange` caller to a state-based [TextFieldState].
 *
 * The state is the source of truth for editing (composition, selection, IME). Internal edits are
 * reported back to the caller, and only *genuinely external* value changes (draft reset, clearing a
 * search field) are pushed into the state.
 *
 * Why the extra [reported] history: a rapid `input text` burst (or Chinese IME composition) can
 * produce several state edits before the caller's `value` catches up. A plain equality guard still
 * sees a stale `value` and would overwrite the state, silently dropping characters. Every non-empty
 * value we have ever reported is remembered so a stale echo is recognised and ignored; a value that
 * was never reported (or the empty string used for an explicit clear) is treated as external and
 * written back.
 */
@Composable
internal fun rememberSyncedTextFieldState(
    value: String,
    onValueChange: (String) -> Unit,
): TextFieldState {
    val state = rememberTextFieldState(value)
    val latestValue by rememberUpdatedState(value)
    val latestOnChange by rememberUpdatedState(onValueChange)
    val reported = remember { ArrayDeque<String>() }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text.isNotEmpty()) {
                    reported.addLast(text)
                    if (reported.size > 32) reported.removeFirst()
                }
                if (text != latestValue) latestOnChange(text)
            }
    }
    LaunchedEffect(value) {
        val current = state.text.toString()
        if (value == current) return@LaunchedEffect
        // An in-flight echo of our own edits (or a stale prefix during append) must not overwrite state.
        if (value.isNotEmpty() && (value in reported || current.startsWith(value))) {
            return@LaunchedEffect
        }
        state.edit { replace(0, length, value) }
        reported.clear()
    }
    return state
}

/**
 * Maps the legacy `singleLine` / `minLines` / `maxLines` trio onto the state API's line limits.
 * A single-line field ignores the line counts, mirroring the old `maxLines = 1` behaviour.
 */
internal fun rememberLineLimits(
    singleLine: Boolean,
    minLines: Int = 1,
    maxLines: Int = Int.MAX_VALUE,
): TextFieldLineLimits = if (singleLine) {
    TextFieldLineLimits.SingleLine
} else {
    TextFieldLineLimits.MultiLine(minLines, maxLines)
}

/**
 * Bridges the legacy [KeyboardActions] (still used by a few callers) to the state API's
 * [KeyboardActionHandler]. The first configured action wins; when its scope invokes
 * `defaultKeyboardAction` we forward to `performDefaultAction` so IME defaults are preserved.
 * Returns null for [KeyboardActions.Default] so the field keeps its normal default behaviour.
 */
internal fun KeyboardActions.toKeyboardActionHandler(): KeyboardActionHandler? {
    val action = onDone ?: onGo ?: onNext ?: onPrevious ?: onSearch ?: onSend ?: return null
    return KeyboardActionHandler { performDefaultAction ->
        val scope = object : KeyboardActionScope {
            override fun defaultKeyboardAction(imeAction: ImeAction) = performDefaultAction()
        }
        action.invoke(scope)
    }
}

/**
 * Adapts a legacy [VisualTransformation] to an [OutputTransformation] for the state API.
 * Only span/paragraph styling is carried over (the project's only non-None transformation is
 * the Json5 highlighter, which uses an identity offset mapping). Returns null for
 * [VisualTransformation.None], which is the state API's "no transformation" value.
 */
internal fun VisualTransformation.toOutputTransformation(): OutputTransformation? {
    if (this === VisualTransformation.None) return null
    return OutputTransformation {
        val transformed = filter(AnnotatedString(originalText.toString()))
        transformed.text.spanStyles.forEach { range ->
            addStyle(range.item, range.start, range.end)
        }
        transformed.text.paragraphStyles.forEach { range ->
            addStyle(range.item, range.start, range.end)
        }
    }
}
