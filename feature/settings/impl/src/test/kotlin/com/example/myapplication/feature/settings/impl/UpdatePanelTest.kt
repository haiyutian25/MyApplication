package com.example.myapplication.feature.settings.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.domain.error.AppError
import com.example.myapplication.domain.model.AppUpdateInfo
import com.example.myapplication.feature.settings.impl.update.UpdateState
import com.example.myapplication.ui.platform.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The update entry and dialog as they are drawn from a state.
 *
 * The update flow has more branches than anything else in the app, so what each branch looks like
 * is worth pinning down: the same state must always say the same thing, whichever screen — the
 * settings or the about screen — happens to show it.
 */
@RunWith(RobolectricTestRunner::class)
class UpdatePanelTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the entry shows the version of the installed build`() {
        setEntry(state = UpdateState(currentVersion = "1.2.3"))

        composeRule.onNodeWithText("1.2.3", substring = true).assertIsDisplayed()
    }

    @Test
    fun `the entry says that a check is running`() {
        setEntry(state = UpdateState(currentVersion = "1.2.3", isChecking = true))

        composeRule.onNodeWithText("Checking…").assertIsDisplayed()
    }

    @Test
    fun `pressing the entry reports it`() {
        var presses = 0
        composeRule.setContent {
            MyApplicationTheme {
                UpdateEntry(state = UpdateState(), onClick = { presses++ })
            }
        }

        composeRule.onNodeWithText("Check for updates").performClick()

        assertEquals(1, presses)
    }

    @Test
    fun `a newer build is offered with its version`() {
        setDialog(
            state = UpdateState(
                currentVersion = "1.0.0",
                info = NEWER_INFO,
            ),
        )

        composeRule.onNodeWithText("Version 1.1.0 is available").assertIsDisplayed()
    }

    @Test
    fun `a newer build shows its release notes`() {
        setDialog(state = UpdateState(currentVersion = "1.0.0", info = NEWER_INFO))

        composeRule.onNodeWithText("What changed").assertIsDisplayed()
    }

    @Test
    fun `the installed build being the newest is said so`() {
        setDialog(
            state = UpdateState(
                currentVersion = "1.0.0",
                info = NEWER_INFO.copy(hasUpdate = false),
            ),
        )

        composeRule.onNodeWithText("You are up to date").assertIsDisplayed()
    }

    @Test
    fun `a network failure reads as a network failure`() {
        setDialog(
            state = UpdateState(
                currentVersion = "1.0.0",
                error = AppError.Network(detail = "offline"),
            ),
        )

        composeRule
            .onNodeWithText("The releases could not be reached", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun `a refused request reads as a refused request, not as being offline`() {
        // The whole point of the error model: these two are not the same thing to the reader.
        setDialog(
            state = UpdateState(
                currentVersion = "1.0.0",
                error = AppError.Authentication(detail = "403"),
            ),
        )

        composeRule
            .onNodeWithText("The publishing service refused the request", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun `an unknown failure falls back to what it says about itself`() {
        setDialog(
            state = UpdateState(
                currentVersion = "1.0.0",
                error = AppError.Unknown(detail = "Something unexpected"),
            ),
        )

        composeRule.onNodeWithText("Something unexpected").assertIsDisplayed()
    }

    @Test
    fun `a download reports how far it has come`() {
        setDialog(
            state = UpdateState(
                currentVersion = "1.0.0",
                isDownloading = true,
                downloadProgress = 0.4f,
                info = NEWER_INFO,
            ),
        )

        composeRule.onNodeWithText("Downloading…").assertIsDisplayed()
    }

    private fun setEntry(state: UpdateState) {
        composeRule.setContent {
            MyApplicationTheme { UpdateEntry(state = state, onClick = {}) }
        }
    }

    private fun setDialog(state: UpdateState) {
        composeRule.setContent {
            MyApplicationTheme {
                UpdateDialog(
                    state = state,
                    onDownload = {},
                    onOpenRelease = {},
                    onDismiss = {},
                )
            }
        }
    }
}

private val NEWER_INFO = AppUpdateInfo(
    currentVersion = "1.0.0",
    latestVersion = "1.1.0",
    hasUpdate = true,
    releaseTitle = "v1.1.0",
    releaseNotes = "What changed",
    releaseUrl = "https://example.com/release",
    apkDownloadUrl = "https://example.com/app.apk",
)
