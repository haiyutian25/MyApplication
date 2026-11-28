package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.AppLanguage
import kotlinx.coroutines.flow.Flow

/**
 * Holds the language the app is shown in.
 *
 * Where the value lives is left to the implementation: on Android the platform keeps it with the
 * app, so that the system settings screen and the app share one setting.
 */
interface AppLanguageRepository {
    /**
     * The language the app is currently shown in.
     */
    val appLanguage: AppLanguage

    /**
     * A [Flow] that emits the language the app is currently shown in, starting with the current
     * one.
     */
    val appLanguageFlow: Flow<AppLanguage>

    /**
     * Shows the app in [appLanguage] from now on.
     */
    fun setAppLanguage(appLanguage: AppLanguage)
}
