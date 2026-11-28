package com.example.myapplication.feature.settings.impl

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.domain.model.AppLanguage
import com.example.myapplication.domain.model.AppTheme
import com.example.myapplication.ui.platform.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The settings page as it is drawn from a state.
 *
 * What is worth pinning down here is that the page says what the state holds — which theme and
 * which language are in effect — and that each entry reports the event its row stands for. The
 * menus themselves are drawn in a pop-up window, which is why the page's own entries are what these
 * tests press.
 */
@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the appearance group and its entries are shown`() {
        setContent(state = SettingsState())

        composeRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeRule.onNodeWithText("Mascots").assertIsDisplayed()
        composeRule.onNodeWithText("Particle text").assertIsDisplayed()
    }

    @Test
    fun `the about group is shown`() {
        setContent(state = SettingsState())

        // The word is the group's title and the entry's name, so both nodes are expected.
        composeRule.onAllNodesWithText("About").assertCountEquals(2)
    }

    @Test
    fun `the theme the state holds is the one shown`() {
        setContent(state = SettingsState(appTheme = AppTheme.DARK))

        // The row shows the theme by name, so a state of DARK must not read as the default.
        composeRule.onNodeWithText("Dark", substring = true).assertIsDisplayed()
    }

    @Test
    fun `the language the state holds is the one shown`() {
        setContent(state = SettingsState(appLanguage = AppLanguage.ENGLISH))

        composeRule.onNodeWithText("English", substring = true).assertIsDisplayed()
    }

    @Test
    fun `pressing the mascots entry asks to open it`() {
        var opened = false
        setContent(state = SettingsState(), onNavigateToMascots = { opened = true })

        composeRule.onNodeWithText("Mascots").performClick()

        assertTrue("the mascots entry did not report a press", opened)
    }

    @Test
    fun `pressing the particle text entry asks to open it`() {
        var opened = false
        setContent(state = SettingsState(), onNavigateToParticleText = { opened = true })

        composeRule.onNodeWithText("Particle text").performClick()

        assertTrue("the particle text entry did not report a press", opened)
    }

    @Test
    fun `pressing the about entry asks to open it`() {
        var opened = false
        setContent(state = SettingsState(), onNavigateToAbout = { opened = true })

        // The entry is the clickable one; the group title above it is not.
        composeRule.onNode(hasText("About") and hasClickAction()).performClick()

        assertTrue("the about entry did not report a press", opened)
    }

    @Test
    fun `every entry the page offers reports its own event`() {
        // The page is a list of entries, so the failure worth catching is one entry wired to
        // another entry's destination.
        val opened = mutableListOf<String>()
        setContent(
            state = SettingsState(),
            onNavigateToMascots = { opened += "mascots" },
            onNavigateToParticleText = { opened += "particle" },
            onNavigateToAbout = { opened += "about" },
        )

        composeRule.onNodeWithText("Particle text").performClick()
        composeRule.onNodeWithText("Mascots").performClick()

        assertEquals(listOf("particle", "mascots"), opened)
    }

    private fun setContent(
        state: SettingsState,
        onNavigateToMascots: () -> Unit = {},
        onNavigateToParticleText: () -> Unit = {},
        onNavigateToAbout: () -> Unit = {},
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                SettingsContent(
                    state = state,
                    onEvent = {},
                    onNavigateBack = {},
                    onNavigateToAboutScreen = onNavigateToAbout,
                    onNavigateToMascotsScreen = onNavigateToMascots,
                    onNavigateToParticleTextScreen = onNavigateToParticleText,
                )
            }
        }
    }
}
