package com.example.myapplication.feature.settings.impl.update

import com.example.myapplication.ui.platform.mvi.Reducer

/**
 * The state transitions of the update flow.
 *
 * Every transition is a pure function of the state and the event that arrived, so the whole flow —
 * what a check does to the dialog, what a download does to its progress, what a failure leaves
 * behind — can be tested by calling this, with no network and no ViewModel.
 */
internal val updateReducer = Reducer<UpdateState, UpdateUiEvent> { state, event ->
    when (event) {
        // Asking for something changes nothing by itself; the work reports what it did.
        UpdateUiEvent.CheckRequested,
        UpdateUiEvent.DownloadRequested,
        UpdateUiEvent.OpenReleasePageRequested,
        -> state

        UpdateUiEvent.Dismissed -> UpdateState(currentVersion = state.currentVersion)

        is UpdateUiEvent.CurrentVersionLoaded -> state.copy(
            currentVersion = event.currentVersion,
        )

        UpdateUiEvent.CheckStarted -> state.copy(
            isChecking = true,
            error = null,
        )

        is UpdateUiEvent.CheckSucceeded -> state.copy(
            isChecking = false,
            info = event.info,
            error = null,
        )

        is UpdateUiEvent.UpdateFailed -> state.copy(
            isChecking = false,
            isDownloading = false,
            downloadProgress = null,
            error = event.error,
        )

        UpdateUiEvent.DownloadStarted -> state.copy(
            isDownloading = true,
            downloadProgress = 0f,
            error = null,
        )

        is UpdateUiEvent.DownloadProgressed -> state.copy(
            downloadProgress = event.progress,
        )

        UpdateUiEvent.DownloadFinished -> state.copy(
            isDownloading = false,
            downloadProgress = 1f,
        )
    }
}
