package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.error.AppError
import com.example.myapplication.domain.error.AppResult
import com.example.myapplication.domain.model.AppUpdateInfo
import com.example.myapplication.domain.repository.AppUpdateRepository
import java.io.File
import javax.inject.Inject

/**
 * Downloads a published build of the app, and hands it to the installer.
 *
 * The two steps are one use case because a download that is never installed is of no use: the
 * caller hands over the build the last check found, and this use case does the rest.
 */
class DownloadAppUpdateUseCase @Inject constructor(
    private val appUpdateRepository: AppUpdateRepository,
) {
    /**
     * Downloads and installs the build described by [info], reporting the download's progress.
     */
    suspend operator fun invoke(
        info: AppUpdateInfo?,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): AppResult<File> {
        val downloadUrl = info?.apkDownloadUrl?.takeIf { it.isNotBlank() }
            ?: return AppResult.Failure(
                error = AppError.Business(detail = "No published build to install"),
            )

        return when (val result = appUpdateRepository.downloadUpdate(downloadUrl, onProgress)) {
            is AppResult.Success -> {
                appUpdateRepository.installUpdate(result.data)
                result
            }
            is AppResult.Failure -> result
        }
    }
}

/**
 * Opens the page a release of the app was published on, for the notes a download does not carry.
 */
class OpenReleasePageUseCase @Inject constructor(
    private val appUpdateRepository: AppUpdateRepository,
) {
    /**
     * Opens [info]'s release page, if the check it came from found one.
     */
    operator fun invoke(info: AppUpdateInfo?) {
        val url = info?.releaseUrl?.takeIf { it.isNotBlank() } ?: return
        appUpdateRepository.openUrl(url = url)
    }
}
