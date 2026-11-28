package com.example.myapplication.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.myapplication.core.navigation.rememberAppNavigator
import com.example.myapplication.feature.main.api.RootNavRoute
import com.example.myapplication.feature.main.impl.mainFeatureEntries
import com.example.myapplication.feature.settings.impl.settingsFeatureEntries

/**
 * The top-level navigation of the app, built on Navigation 3.
 *
 * The back stack is a plain observable list of navigation keys that the app owns: navigating
 * forward adds a key, and going back removes the last one. [rememberAppNavigator] keeps that stack
 * across configuration changes and process death, and [NavDisplay] renders the destination on top
 * of it.
 *
 * The stack always starts on [RootNavRoute], which is the destination that decides what the app
 * shows first. Whether this is a first launch is read from disk, and the answer arrives after the
 * first composition, so it cannot choose the starting destination: a stack built from a value that
 * is not known yet would be stuck on whatever it guessed. Leaving the decision to the destination
 * means there is one place it is made, and the stack only ever moves forward from it.
 *
 * This is the only place that knows which features the app is made of, and it knows them only by
 * the entries each feature publishes. The screens themselves are built inside the feature that owns
 * them, so the app layer depends on no feature's implementation of a screen. The flows that cross
 * from one feature into another, and the ones that leave the app, go through [AppCoordinator].
 */
@Composable
fun AppNavigation() {
    val activity = LocalActivity.current
    val navigator = rememberAppNavigator(RootNavRoute)
    val coordinator = remember(navigator) { AppCoordinator(navigator = navigator) }

    NavDisplay(
        entryDecorators = listOf(
            // Keeps saveable state, such as scroll position, per destination.
            rememberSaveableStateHolderNavEntryDecorator(),
            // Scopes each destination's ViewModel to its own navigation entry.
            rememberViewModelStoreNavEntryDecorator(),
        ),
        backStack = navigator.navigationState,
        onBack = { navigator.goBack() },
        entryProvider = entryProvider {
            mainFeatureEntries(
                onOnboardingFinished = coordinator::onOnboardingFinished,
                onOpenSettings = coordinator::onOpenSettings,
                onNavigateBack = {
                    // The home screen is the last destination, so going back from it closes the
                    // app rather than leaving an empty stack.
                    if (!coordinator.onNavigateBack()) {
                        activity?.finish()
                    }
                },
            )
            settingsFeatureEntries(
                navigator = navigator,
                onLeaveFeature = { coordinator.onNavigateBack() },
            )
        },
    )
}
