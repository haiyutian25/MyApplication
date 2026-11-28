package com.example.myapplication.feature.settings.impl

import com.example.myapplication.domain.error.AppResult
import com.example.myapplication.domain.repository.AppLanguageRepository
import com.example.myapplication.domain.repository.UserPreferencesRepository
import com.example.myapplication.domain.usecase.CheckForAppUpdateUseCase
import com.example.myapplication.domain.usecase.DownloadAppUpdateUseCase
import com.example.myapplication.domain.usecase.OpenReleasePageUseCase
import com.example.myapplication.feature.settings.impl.update.UpdateStateHolder
import com.example.myapplication.feature.settings.impl.update.UpdateUiEvent
import com.example.myapplication.ui.platform.mvi.MviViewModel
import com.example.myapplication.ui.platform.mvi.NoEffect
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Manages the state and behavior of the settings screen, and of the about screen, which offers the
 * same update check.
 *
 * The theme and the language are not this screen's own state: the app draws every screen in them,
 * so they are followed from the repositories that own them and written back through the same ones.
 * There is no rule between a value and its storage here, so no case of its own sits in between. The
 * update flow is shared with the about screen through [UpdateStateHolder], so that a check started
 * on one screen is the check the other shows.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val appLanguageRepository: AppLanguageRepository,
    private val checkForAppUpdate: CheckForAppUpdateUseCase,
    private val downloadAppUpdate: DownloadAppUpdateUseCase,
    private val openReleasePage: OpenReleasePageUseCase,
    private val updateState: UpdateStateHolder,
) : MviViewModel<SettingsState, SettingsUiEvent, NoEffect>(
    initialState = SettingsState(
        appTheme = userPreferencesRepository.appTheme,
        appLanguage = appLanguageRepository.appLanguage,
        update = updateState.state.value,
    ),
) {
    private val currentVersionName: String = checkForAppUpdate.currentVersionName()

    init {
        updateState.reduce(
            event = UpdateUiEvent.CurrentVersionLoaded(currentVersion = currentVersionName),
        )

        launch {
            userPreferencesRepository.appThemeFlow.collect { appTheme ->
                onEvent(SettingsUiEvent.ThemeChanged(appTheme = appTheme))
            }
        }
        launch {
            appLanguageRepository.appLanguageFlow.collect { appLanguage ->
                onEvent(SettingsUiEvent.LanguageChanged(appLanguage = appLanguage))
            }
        }
        // The update flow is shared, so this screen follows it rather than owning it.
        launch {
            updateState.state.collect { update ->
                updateStateOf { current -> current.copy(update = update) }
            }
        }
    }

    override fun handleEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.ThemeSelected -> {
                userPreferencesRepository.setAppTheme(appTheme = event.appTheme)
            }
            is SettingsUiEvent.LanguageSelected -> {
                appLanguageRepository.setAppLanguage(appLanguage = event.appLanguage)
            }
            is SettingsUiEvent.ThemeChanged -> updateStateOf {
                it.copy(appTheme = event.appTheme)
            }
            is SettingsUiEvent.LanguageChanged -> updateStateOf {
                it.copy(appLanguage = event.appLanguage)
            }
            is SettingsUiEvent.Update -> handleUpdateEvent(event = event.event)
        }
    }

    private fun handleUpdateEvent(event: UpdateUiEvent) {
        when (event) {
            UpdateUiEvent.CheckRequested -> requestCheck()
            UpdateUiEvent.DownloadRequested -> requestDownload()
            UpdateUiEvent.OpenReleasePageRequested -> {
                openReleasePage(updateState.state.value.info)
            }
            else -> updateState.reduce(event = event)
        }
    }

    /**
     * Starts a check, unless one is already running: the check takes a while, and asking twice must
     * not mean two of them.
     */
    private fun requestCheck() {
        if (updateState.state.value.isBusy) return

        updateState.reduce(event = UpdateUiEvent.CheckStarted)
        launch {
            when (val result = checkForAppUpdate()) {
                is AppResult.Success -> updateState.reduce(
                    event = UpdateUiEvent.CheckSucceeded(info = result.data),
                )
                is AppResult.Failure -> updateState.reduce(
                    event = UpdateUiEvent.UpdateFailed(error = result.error),
                )
            }
        }
    }

    /**
     * Downloads the build the last check found and opens the installer on it.
     */
    private fun requestDownload() {
        val update = updateState.state.value
        if (update.isDownloading) return

        updateState.reduce(event = UpdateUiEvent.DownloadStarted)
        launch {
            val result = downloadAppUpdate(
                info = update.info,
                onProgress = { downloadedBytes, totalBytes ->
                    val progress = if (totalBytes != null && totalBytes > 0) {
                        downloadedBytes.toFloat() / totalBytes.toFloat()
                    } else {
                        null
                    }
                    updateState.reduce(event = UpdateUiEvent.DownloadProgressed(progress))
                },
            )
            when (result) {
                is AppResult.Success -> updateState.reduce(event = UpdateUiEvent.DownloadFinished)
                is AppResult.Failure -> updateState.reduce(
                    event = UpdateUiEvent.UpdateFailed(error = result.error),
                )
            }
        }
    }

    /**
     * Replaces the state of this screen with the result of [transform].
     */
    private fun updateStateOf(transform: (SettingsState) -> SettingsState) {
        updateState(transform = transform)
    }
}
