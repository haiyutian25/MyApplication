package com.example.myapplication.feature.settings.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Navigation contract of the settings feature.
 */
@Serializable
sealed interface SettingsNavKey : NavKey {
    /**
     * Top-level settings screen.
     */
    @Serializable
    data object Settings : SettingsNavKey

    /**
     * Screen that shows the mascot of the app in each of the states it is drawn in.
     */
    @Serializable
    data object Mascots : SettingsNavKey

    /**
     * Screen that says what the app is — its name, its version and what it does — and where a newer
     * build of it is looked for.
     */
    @Serializable
    data object About : SettingsNavKey

    /**
     * Screen that plays the particle text reel: a galaxy of particles assembles into a word,
     * detonates, and leaves the solid word behind.
     */
    @Serializable
    data object ParticleText : SettingsNavKey
}

/**
 * The route of the settings screen, named for the entry that shows it.
 */
typealias SettingsRoute = SettingsNavKey.Settings

/**
 * The route of the mascots screen, named for the entry that shows it.
 */
typealias MascotsRoute = SettingsNavKey.Mascots

/**
 * The route of the about screen, named for the entry that shows it.
 */
typealias AboutRoute = SettingsNavKey.About

/**
 * The route of the particle text screen, named for the entry that shows it.
 */
typealias ParticleTextRoute = SettingsNavKey.ParticleText
