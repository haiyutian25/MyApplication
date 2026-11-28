package com.example.myapplication.navigation

import androidx.compose.runtime.Stable
import com.example.myapplication.core.navigation.AppNavigator
import com.example.myapplication.feature.main.api.HomeRoute
import com.example.myapplication.feature.settings.api.SettingsRoute

/**
 * Coordinates the flows that cross from one feature into another, and the ones that leave the app.
 *
 * A feature navigates within itself; it does not reach into another feature, and it does not decide
 * where the app goes when its own flow ends. Those decisions are here, in one place, which is what
 * keeps a feature from having to know what else the app contains.
 */
@Stable
class AppCoordinator(private val navigator: AppNavigator) {

    /**
     * Swaps the introduction of the app for the home screen, so that a finished introduction is not
     * left behind the home screen on the back stack.
     */
    fun onOnboardingFinished() {
        navigator.replace(key = HomeRoute)
    }

    /**
     * Opens the settings from the home screen.
     */
    fun onOpenSettings() {
        navigator.navigate(key = SettingsRoute)
    }

    /**
     * Goes back one destination.
     *
     * @return `true` when there was somewhere to go back to, `false` when this was the last
     * destination, in which case the caller closes the app.
     */
    fun onNavigateBack(): Boolean = navigator.goBack()
}
