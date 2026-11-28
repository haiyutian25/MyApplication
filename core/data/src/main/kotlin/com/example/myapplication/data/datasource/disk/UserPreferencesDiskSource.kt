package com.example.myapplication.data.datasource.disk

import com.example.myapplication.domain.model.AppTheme
import kotlinx.coroutines.flow.Flow

/**
 * A data source for persisting user preferences to disk.
 *
 * This is the raw source of the values: it reads and writes what it is given, and it does not know
 * what the values mean or which of them the app is allowed to change.
 *
 * Reading is a [Flow] rather than a getter because the store underneath is: a value written on one
 * screen reaches every screen that is watching, and the first read does not block the thread it
 * happens on.
 */
interface UserPreferencesDiskSource {
    /**
     * Whether the app is currently being launched for the very first time.
     */
    val isFirstLaunch: Flow<Boolean>

    /**
     * The theme that the app should use.
     */
    val appTheme: Flow<AppTheme>

    /**
     * Records that the introduction has been shown.
     */
    suspend fun markFirstLaunchComplete()

    /**
     * Records the theme the app should be drawn in.
     */
    suspend fun setAppTheme(appTheme: AppTheme)
}
