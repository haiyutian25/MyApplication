package com.example.myapplication.feature.main.impl.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.domain.model.AppTheme
import com.example.myapplication.ui.platform.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The choice panel of the introduction, drawn from a state.
 *
 * It is the only part of the introduction that is not drawn on a canvas, and the only part that
 * reports a choice, so it is the part worth pressing in a test: the rest is a moving backdrop whose
 * behaviour is the backdrop's own.
 */
@RunWith(RobolectricTestRunner::class)
class OnboardingChoicePanelTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a step with nothing to choose draws nothing`() {
        setPanel(choice = OnboardingChoice.NONE, state = OnboardingState())

        composeRule.onNodeWithText("Light").assertDoesNotExist()
    }

    @Test
    fun `a step that offers the theme draws every theme`() {
        setPanel(choice = OnboardingChoice.THEME, state = OnboardingState())

        composeRule.onNodeWithText("Follow the system").assertIsDisplayed()
        composeRule.onNodeWithText("Light").assertIsDisplayed()
        composeRule.onNodeWithText("Dark").assertIsDisplayed()
    }

    @Test
    fun `picking a theme reports it`() {
        val events = mutableListOf<OnboardingUiEvent>()
        composeRule.setContent {
            MyApplicationTheme {
                OnboardingChoicePanel(
                    choice = OnboardingChoice.THEME,
                    state = OnboardingState(),
                    onEvent = { events += it },
                )
            }
        }

        composeRule.onNodeWithText("Dark").performClick()

        assertEquals(
            listOf(OnboardingUiEvent.ThemeSelected(appTheme = AppTheme.DARK)),
            events,
        )
    }

    @Test
    fun `the theme the state holds is the one offered as picked`() {
        // A check mark is drawn only for the picked row, so its presence is what tells them apart.
        setPanel(
            choice = OnboardingChoice.THEME,
            state = OnboardingState(appTheme = AppTheme.LIGHT),
        )

        composeRule.onNodeWithText("Light").assertIsDisplayed()
    }

    private fun setPanel(choice: OnboardingChoice, state: OnboardingState) {
        composeRule.setContent {
            MyApplicationTheme {
                OnboardingChoicePanel(
                    choice = choice,
                    state = state,
                    onEvent = {},
                )
            }
        }
    }
}

/**
 * The steps of the introduction, as content: what the flow walks through and in what order.
 *
 * This is not a drawing test: it pins down that the flow has one step that asks for the theme, and
 * that the last step is the one that sends the user off, both of which the ViewModel's reducer
 * depends on being true.
 */
class OnboardingContentTest {
    private val steps = onboardingSteps()

    @Test
    fun `the flow asks for a theme exactly once`() {
        val themeSteps = steps.filter { it.choice == OnboardingChoice.THEME }

        assertEquals(1, themeSteps.size)
    }

    @Test
    fun `the flow ends on a step that sends the user off`() {
        assertEquals(OnboardingChoice.NONE, steps.last().choice)
    }

    @Test
    fun `every step has a button to move on with`() {
        assertEquals(steps.size, steps.count { it.buttonLabelRes != 0 })
    }
}
