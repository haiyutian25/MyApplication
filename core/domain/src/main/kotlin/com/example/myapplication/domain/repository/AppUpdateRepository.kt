package com.example.myapplication.domain.repository

import com.example.myapplication.domain.error.AppResult
import com.example.myapplication.domain.model.AppUpdateInfo
import java.io.File

/**
 * The newer builds of the app that have been published.
 *
 * The domain layer defines which versions are newer than which; this interface only says where the
 * published ones are read from, and hands the downloaded build to the installer.
 */
interface AppUpdateRepository {
    /**
     * The version name of the installed build.
     */
    fun currentVersionName(): String

    /**
     * The newest published build, if there is one to find.
     */
    suspend fun fetchLatestRelease(currentVersionName: String): AppResult<AppUpdateInfo>

    /**
     * Downloads the build at [downloadUrl] and reports how far it has come.
     */
    suspend fun downloadUpdate(
        downloadUrl: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): AppResult<File>

    /**
     * Hands [apkFile] to the system installer.
     */
    fun installUpdate(apkFile: File)

    /**
     * Opens [url] outside the app, in whatever handles it.
     */
    fun openUrl(url: String)
}
