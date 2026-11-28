package com.example.myapplication.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.example.myapplication.core.navigation.AppNavigator
import com.example.myapplication.feature.main.api.HomeRoute
import com.example.myapplication.feature.main.api.RootNavRoute
import com.example.myapplication.feature.settings.api.AboutRoute
import com.example.myapplication.feature.settings.api.SettingsRoute
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * The flows that cross from one feature into another, and the ones that leave the app.
 *
 * This is the app's own integration test: it drives the real [AppCoordinator] over a real
 * Navigation 3 back stack, so what it checks is the cooperation between the shell and the
 * features — that the introduction hands over to the home screen rather than stacking on it, that
 * the settings is opened on top of the home screen, and that going back from the root of the app
 * reports that there was nowhere left to go.
 *
 * The destinations are the real route types the features publish, so a change to any of them shows
 * up here rather than only on a device.
 */
class AppCoordinatorTest {

    private val backStack = NavBackStack<NavKey>(HomeRoute)
    private val navigator = AppNavigator(navigationState = backStack)
    private val coordinator = AppCoordinator(navigator = navigator)

    @Test
    fun `finishing the introduction replaces it with the home screen`() {
        backStack.clear()
        backStack.add(RootNavRoute)

        coordinator.onOnboardingFinished()

        assertEquals(listOf<NavKey>(HomeRoute), backStack)
    }

    @Test
    fun `the introduction is not left behind the home screen`() {
        // The whole reason the swap exists: going back from the home screen must not re-enter the
        // introduction.
        backStack.clear()
        backStack.add(RootNavRoute)

        coordinator.onOnboardingFinished()

        assertFalse(backStack.contains(RootNavRoute))
        assertEquals(1, backStack.size)
    }

    @Test
    fun `opening the settings puts it on top of the home screen`() {
        coordinator.onOpenSettings()

        assertEquals(listOf<NavKey>(HomeRoute, SettingsRoute), backStack)
    }

    @Test
    fun `back from the settings returns to the home screen`() {
        coordinator.onOpenSettings()

        val wentBack = coordinator.onNavigateBack()

        assertTrue(wentBack)
        assertEquals(listOf<NavKey>(HomeRoute), backStack)
    }

    @Test
    fun `back from the home screen reports that there is nowhere to go`() {
        // This is what tells the shell to close the app rather than to leave an empty stack.
        val wentBack = coordinator.onNavigateBack()

        assertFalse(wentBack)
        assertEquals(listOf<NavKey>(HomeRoute), backStack)
    }

    @Test
    fun `a feature going back from its own second page stays where it is`() {
        // The settings feature navigates within itself through the FeatureNavigator; leaving the
        // feature is the app's decision and goes through the coordinator.
        backStack.add(SettingsRoute)
        backStack.add(AboutRoute)

        navigator.goBack()

        assertEquals(listOf<NavKey>(HomeRoute, SettingsRoute), backStack)
    }

    @Test
    fun `leaving the feature from its root goes back to the home screen`() {
        backStack.add(SettingsRoute)

        val left = coordinator.onNavigateBack()

        assertTrue(left)
        assertEquals(listOf<NavKey>(HomeRoute), backStack)
    }
}
