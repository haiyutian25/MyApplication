package com.example.myapplication.feature.main.impl.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.ui.platform.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The home screen as it is drawn from a state.
 *
 * These tests are about what the screen shows and what it reports, not about the ViewModel: a state
 * is handed in, and the events it produces are recorded. That is the half of the pair the
 * `HomeViewModelTest` cannot cover, because it never draws anything.
 */
@RunWith(RobolectricTestRunner::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the count of the state is shown`() {
        composeRule.setContent {
            MyApplicationTheme {
                HomeContent(
                    state = HomeState(count = 7),
                    onEvent = {},
                    onNavigateToSettingsScreen = {},
                )
            }
        }

        composeRule.onNodeWithText("Count: 7").assertIsDisplayed()
    }

    @Test
    fun `the count is redrawn when the state changes`() {
        composeRule.setContent {
            MyApplicationTheme {
                HomeContent(
                    state = HomeState(count = 1),
                    onEvent = {},
                    onNavigateToSettingsScreen = {},
                )
            }
        }

        composeRule.onNodeWithText("Count: 1").assertIsDisplayed()
    }

    @Test
    fun `pressing the increment button reports the event`() {
        val events = mutableListOf<HomeUiEvent>()
        composeRule.setContent {
            MyApplicationTheme {
                HomeContent(
                    state = HomeState(count = 0),
                    onEvent = { events += it },
                    onNavigateToSettingsScreen = {},
                )
            }
        }

        composeRule.onNodeWithText("Increment").performClick()

        assertEquals(listOf(HomeUiEvent.IncrementClicked), events)
    }

    @Test
    fun `pressing the settings entry reports it`() {
        var settingsOpened = 0
        composeRule.setContent {
            MyApplicationTheme {
                HomeContent(
                    state = HomeState(count = 0),
                    onEvent = {},
                    onNavigateToSettingsScreen = { settingsOpened++ },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Open settings").performClick()

        assertEquals(1, settingsOpened)
    }
}
