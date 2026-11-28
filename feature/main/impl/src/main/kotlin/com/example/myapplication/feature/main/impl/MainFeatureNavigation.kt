package com.example.myapplication.feature.main.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.myapplication.feature.main.api.HomeRoute
import com.example.myapplication.feature.main.api.RootNavRoute
import com.example.myapplication.feature.main.impl.home.HomeScreen
import com.example.myapplication.feature.main.impl.rootnav.RootNavScreen

/**
 * The destinations of the main feature, registered where the feature lives.
 *
 * This is the feature's navigation contract with the app shell: the shell adds these entries to the
 * back stack it owns and never has to know which screens the feature is made of. The screens are
 * built here, so the app layer does not import them.
 *
 * The flows that leave the feature are handed in as callbacks, because deciding where the app goes
 * when one of them ends belongs to the app: the introduction asks for the home screen to replace it
 * on the stack, and the home screen offers the way into another feature and the way out of the app.
 *
 * @param onOnboardingFinished the introduction is over, and the home screen should replace it.
 * @param onOpenSettings the user asked from the home screen to open the settings.
 * @param onNavigateBack the user went back from the home screen, which is the last destination.
 */
fun EntryProviderScope<NavKey>.mainFeatureEntries(
    onOnboardingFinished: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    entry<RootNavRoute> {
        RootNavScreen(onNavigateToHomeScreen = onOnboardingFinished)
    }
    entry<HomeRoute> {
        HomeScreen(
            onNavigateBack = onNavigateBack,
            onNavigateToSettingsScreen = onOpenSettings,
        )
    }
}
