package com.example.myapplication.data.repository.appupdate

import com.example.myapplication.data.datasource.system.AppInstallation
import com.example.myapplication.data.mapper.AppUpdateMapper
import com.example.myapplication.data.mapper.ErrorMapper
import com.example.myapplication.domain.error.AppResult
import com.example.myapplication.domain.model.AppUpdateInfo
import com.example.myapplication.domain.repository.AppUpdateRepository
import com.example.myapplication.network.remote.AppUpdateRemoteDataSource
import java.io.File
import javax.inject.Inject

/**
 * The default implementation of the domain's [AppUpdateRepository].
 *
 * It reads the published releases through the network data source, turns what it finds into the
 * app's business model, and turns the failures of the network libraries into the app's one error
 * model. Whether a found release is an update of the installed build is a business rule, so it is
 * left to the domain layer to decide.
 */
class AppUpdateRepositoryImpl @Inject constructor(
    private val remoteDataSource: AppUpdateRemoteDataSource,
    private val installation: AppInstallation,
    private val errorMapper: ErrorMapper,
) : AppUpdateRepository {

    override fun currentVersionName(): String = installation.currentVersionName()

    override suspend fun fetchLatestRelease(currentVersionName: String): AppResult<AppUpdateInfo> =
        remoteDataSource
            .latestRelease(currentVersionName)
            .fold(
                onSuccess = { release ->
                    AppResult.Success(
                        data = AppUpdateMapper.toAppUpdateInfo(
                            release = release,
                            currentVersion = currentVersionName,
                        ),
                    )
                },
                onFailure = { throwable ->
                    AppResult.Failure(error = errorMapper.toAppError(throwable))
                },
            )

    override suspend fun downloadUpdate(
        downloadUrl: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): AppResult<File> = remoteDataSource
        .downloadApk(
            downloadUrl = downloadUrl,
            destinationDir = installation.cacheDirectory(),
            onProgress = onProgress,
        )
        .fold(
            onSuccess = { file -> AppResult.Success(data = file) },
            onFailure = { throwable ->
                AppResult.Failure(error = errorMapper.toAppError(throwable))
            },
        )

    override fun installUpdate(apkFile: File) {
        installation.install(apkFile = apkFile)
    }

    override fun openUrl(url: String) {
        installation.openUrl(url = url)
    }
}
