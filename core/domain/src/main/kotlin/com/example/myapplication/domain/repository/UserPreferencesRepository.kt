package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.AppTheme
import kotlinx.coroutines.flow.Flow

/**
 * The preferences the user has set for the app as a whole.
 *
 * This is an interface of the domain layer: the data layer implements it, and the presentation
 * layer depends on it. Neither side has to know what it is stored in.
 *
 * Writing returns at once: the value is written out of the caller's way, so that a screen that
 * changes a preference and then goes away still has the change recorded.
 */
interface UserPreferencesRepository {
    /**
     * Whether the app is currently being launched for the very first time.
     */
    val isFirstLaunch: Boolean

    /**
     * A [Flow] that emits whether the app is being launched for the first time, starting with the
     * current answer, so that a screen following it sees the introduction end without asking again.
     */
    val isFirstLaunchFlow: Flow<Boolean>

    /**
     * The theme that the app should use.
     */
    val appTheme: AppTheme

    /**
     * A [Flow] that emits the theme the app should use, starting with the current one.
     */
    val appThemeFlow: Flow<AppTheme>

    /**
     * Marks the first launch of the app as having completed.
     */
    fun markFirstLaunchComplete()

    /**
     * Updates the theme that the app should use.
     */
    fun setAppTheme(appTheme: AppTheme)
}
