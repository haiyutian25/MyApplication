package com.example.myapplication.feature.settings.impl

import com.example.myapplication.domain.model.AppLanguage
import com.example.myapplication.domain.model.AppTheme
import com.example.myapplication.feature.settings.impl.update.UpdateState
import com.example.myapplication.feature.settings.impl.update.UpdateUiEvent
import com.example.myapplication.ui.platform.mvi.UiEvent
import com.example.myapplication.ui.platform.mvi.UiState

/**
 * The state of the settings screen, and of the about screen, which shows the same entries in
 * another arrangement.
 */
data class SettingsState(
    val appTheme: AppTheme = AppTheme.DEFAULT,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val update: UpdateState = UpdateState(),
) : UiState

/**
 * What can happen on the settings screen.
 *
 * The update flow keeps its own events, so the screen reports them as [Update], and this one type
 * covers everything the screen can say.
 */
sealed interface SettingsUiEvent : UiEvent {
    /**
     * The user has picked the theme the app should be drawn in.
     */
    data class ThemeSelected(val appTheme: AppTheme) : SettingsUiEvent

    /**
     * The user has picked the language the app should be shown in.
     */
    data class LanguageSelected(val appLanguage: AppLanguage) : SettingsUiEvent

    /**
     * The theme has changed in the data layer.
     */
    data class ThemeChanged(val appTheme: AppTheme) : SettingsUiEvent

    /**
     * The language has changed in the data layer.
     */
    data class LanguageChanged(val appLanguage: AppLanguage) : SettingsUiEvent

    /**
     * Something happened to the update flow.
     */
    data class Update(val event: UpdateUiEvent) : SettingsUiEvent
}
