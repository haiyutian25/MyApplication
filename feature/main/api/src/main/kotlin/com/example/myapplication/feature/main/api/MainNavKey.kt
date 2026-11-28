package com.example.myapplication.feature.main.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Navigation contract of the main feature.
 */
@Serializable
sealed interface MainNavKey : NavKey {
    /**
     * First-launch welcome / root navigation screen.
     */
    @Serializable
    data object RootNav : MainNavKey

    /**
     * Main home screen.
     */
    @Serializable
    data object Home : MainNavKey
}

/**
 * The route of the root navigation, named for the shell that starts on it.
 */
typealias RootNavRoute = MainNavKey.RootNav

/**
 * The route of the home screen, named for the entry that shows it.
 */
typealias HomeRoute = MainNavKey.Home
