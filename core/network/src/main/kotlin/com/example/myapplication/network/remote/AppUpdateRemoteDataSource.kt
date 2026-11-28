package com.example.myapplication.network.remote

import com.example.myapplication.network.model.ReleaseDto
import java.io.File

/**
 * The publishing service the app's releases are read from.
 *
 * Like every other data source of the app, it does not throw: a request that fails returns a
 * [Result] carrying the failure, and the data layer decides what that failure means.
 */
interface AppUpdateRemoteDataSource {
    /**
     * The newest published release.
     */
    suspend fun latestRelease(currentVersionName: String): Result<ReleaseDto>

    /**
     * The notes of the release published as [versionName].
     */
    suspend fun releaseNotes(versionName: String): Result<String>

    /**
     * Downloads the build at [downloadUrl] into [destinationDir] and reports how far it has come.
     */
    suspend fun downloadApk(
        downloadUrl: String,
        destinationDir: File,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): Result<File>
}
