package com.example.myapplication.feature.settings.impl.update

import com.example.myapplication.domain.error.AppError
import com.example.myapplication.domain.model.AppUpdateInfo
import com.example.myapplication.ui.platform.mvi.UiEvent

/**
 * What can happen to the update flow.
 *
 * Everything the user can do, and every result that comes back from the domain layer, is one of
 * these: the ViewModel handles them the same way, so a result cannot take a path a press cannot.
 */
sealed interface UpdateUiEvent : UiEvent {
    /**
     * The user has asked whether a newer build has been published.
     */
    data object CheckRequested : UpdateUiEvent

    /**
     * The user has asked for the build the last check found to be downloaded and installed.
     */
    data object DownloadRequested : UpdateUiEvent

    /**
     * The user has asked for the release page of the build the last check found.
     */
    data object OpenReleasePageRequested : UpdateUiEvent

    /**
     * The user has closed what the last check found.
     */
    data object Dismissed : UpdateUiEvent

    /**
     * The installed version has been read.
     */
    data class CurrentVersionLoaded(val currentVersion: String) : UpdateUiEvent

    /**
     * A check has started.
     */
    data object CheckStarted : UpdateUiEvent

    /**
     * A check has found the newest published build.
     */
    data class CheckSucceeded(val info: AppUpdateInfo) : UpdateUiEvent

    /**
     * A check or a download has failed.
     */
    data class UpdateFailed(val error: AppError) : UpdateUiEvent

    /**
     * A download has started.
     */
    data object DownloadStarted : UpdateUiEvent

    /**
     * A download has come further along.
     */
    data class DownloadProgressed(val progress: Float?) : UpdateUiEvent

    /**
     * A download has finished, and the installer has been opened on it.
     */
    data object DownloadFinished : UpdateUiEvent
}
