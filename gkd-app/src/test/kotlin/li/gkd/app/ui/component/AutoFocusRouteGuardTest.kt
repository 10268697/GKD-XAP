package li.gkd.app.ui.component

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A search field expands with a delayed auto-focus. If the user navigates before that delay
 * elapses, the covered page stays composed and a naive requestFocus steals focus back to the
 * hidden field (keyboard pops on the new page). The route guard must suppress it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class AutoFocusRouteGuardTest {
    @get:Rule val compose = createComposeRule()

    private val route = mutableStateOf("page-a")

    private fun setContent() {
        route.value = "page-a"
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalActiveRoute provides { route.value }) {
                Column {
                    BasicTextField(
                        value = "",
                        onValueChange = {},
                        modifier = Modifier.autoFocus().testTag("field"),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    @Test fun delayedAutoFocusIsSkippedWhenRouteChanged() {
        setContent()
        compose.onNodeWithTag("field").assertIsNotFocused()
        // Navigate while the 300ms auto-focus timer is still pending.
        compose.mainClock.advanceTimeBy(100)
        route.value = "page-b"
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        compose.onNodeWithTag("field").assertIsNotFocused()
    }

    @Test fun delayedAutoFocusStillRunsWhenRouteIsStable() {
        setContent()
        compose.onNodeWithTag("field").assertIsNotFocused()
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        compose.onNodeWithTag("field").assertIsFocused()
    }
}
