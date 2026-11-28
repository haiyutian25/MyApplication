package com.example.myapplication.feature.settings.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.myapplication.core.navigation.FeatureNavigator
import com.example.myapplication.feature.settings.api.AboutRoute
import com.example.myapplication.feature.settings.api.MascotsRoute
import com.example.myapplication.feature.settings.api.ParticleTextRoute
import com.example.myapplication.feature.settings.api.SettingsRoute

/**
 * The destinations of the settings feature, registered where the feature lives.
 *
 * The screens inside the feature are built here and wired to each other through [navigator], which
 * is the feature navigating within itself: the settings screen opens the about screen, the mascots
 * screen and the particle text screen, and each of them goes back. The app shell never learns which
 * of these screens exist.
 *
 * Going back from the root of the feature leaves the feature, which is the app's decision, so it is
 * handed in as [onLeaveFeature].
 *
 * @param navigator the navigation the feature may use within itself.
 * @param onLeaveFeature the user went back from the root of the feature.
 */
fun EntryProviderScope<NavKey>.settingsFeatureEntries(
    navigator: FeatureNavigator,
    onLeaveFeature: () -> Unit,
) {
    entry<SettingsRoute> {
        SettingsScreen(
            onNavigateBack = onLeaveFeature,
            onNavigateToAboutScreen = { navigator.navigate(key = AboutRoute) },
            onNavigateToMascotsScreen = { navigator.navigate(key = MascotsRoute) },
            onNavigateToParticleTextScreen = { navigator.navigate(key = ParticleTextRoute) },
        )
    }
    entry<AboutRoute> {
        AboutScreen(onNavigateBack = { navigator.goBack() })
    }
    entry<MascotsRoute> {
        MascotsScreen(onNavigateBack = { navigator.goBack() })
    }
    entry<ParticleTextRoute> {
        ParticleTextScreen(onNavigateBack = { navigator.goBack() })
    }
}
