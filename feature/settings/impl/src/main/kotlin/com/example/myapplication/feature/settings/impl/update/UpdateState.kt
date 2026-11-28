package com.example.myapplication.feature.settings.impl.update

import com.example.myapplication.domain.error.AppError
import com.example.myapplication.domain.model.AppUpdateInfo
import com.example.myapplication.ui.platform.mvi.UiState

/**
 * The state of the update flow as the settings screen and the about screen draw it: the version of
 * the installed app, whether a check or a download is running, how far the download has come, and
 * what the last check found.
 */
data class UpdateState(
    val currentVersion: String = "",
    val isChecking: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float? = null,
    val info: AppUpdateInfo? = null,
    val error: AppError? = null,
) : UiState {
    /**
     * Whether a check or a download is running, in which case neither can be started again.
     */
    val isBusy: Boolean get() = isChecking || isDownloading
}
