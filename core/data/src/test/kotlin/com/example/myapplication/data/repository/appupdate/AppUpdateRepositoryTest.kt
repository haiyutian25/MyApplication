package com.example.myapplication.data.repository.appupdate

import com.example.myapplication.data.datasource.system.AppInstallation
import com.example.myapplication.data.mapper.ErrorMapper
import com.example.myapplication.domain.error.AppError
import com.example.myapplication.testing.SilentAppLogger
import com.example.myapplication.domain.error.dataOrNull
import com.example.myapplication.domain.error.errorOrNull
import com.example.myapplication.network.NetworkException
import com.example.myapplication.network.model.ReleaseDto
import com.example.myapplication.network.remote.AppUpdateRemoteDataSource
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test
import java.io.File
import java.io.IOException

/**
 * The repository that joins the network data source to the app's business model.
 *
 * What is worth testing here is the seam: a release that came back is turned into the model with
 * the version stripped of its tag prefix, and a failure that came back is turned into the app's one
 * error model rather than passed on as whatever the library threw.
 */
class AppUpdateRepositoryTest {

    @Test
    fun `a found release becomes the business model of the installed version`() = runTest {
        val repository = repositoryWith(release = Result.success(RELEASE.copy(tagName = "v1.2.3")))

        val result = repository.fetchLatestRelease(currentVersionName = "1.0.0")

        assertEquals("1.2.3", result.dataOrNull()?.latestVersion)
        assertEquals("1.0.0", result.dataOrNull()?.currentVersion)
    }

    @Test
    fun `the repository does not decide whether the release is an update`() = runTest {
        // The rule belongs to the domain layer, so a far newer release still comes back undecided.
        val repository = repositoryWith(release = Result.success(RELEASE.copy(tagName = "v9.9.9")))

        val result = repository.fetchLatestRelease(currentVersionName = "1.0.0")

        assertEquals(false, result.dataOrNull()?.hasUpdate)
    }

    @Test
    fun `a refused request becomes an authentication failure`() = runTest {
        val repository = repositoryWith(
            release = Result.failure(NetworkException(statusCode = 403)),
        )

        val result = repository.fetchLatestRelease(currentVersionName = "1.0.0")

        assertInstanceOf(AppError.Authentication::class.java, result.errorOrNull())
    }

    @Test
    fun `a missing release becomes a business failure`() = runTest {
        val repository = repositoryWith(
            release = Result.failure(NetworkException(statusCode = 404)),
        )

        val result = repository.fetchLatestRelease(currentVersionName = "1.0.0")

        assertInstanceOf(AppError.Business::class.java, result.errorOrNull())
    }

    @Test
    fun `an io failure becomes a network failure`() = runTest {
        val repository = repositoryWith(release = Result.failure(IOException("offline")))

        val result = repository.fetchLatestRelease(currentVersionName = "1.0.0")

        assertInstanceOf(AppError.Network::class.java, result.errorOrNull())
    }

    @Test
    fun `the installed version is the one the installation reports`() {
        val repository = repositoryWith(release = Result.success(RELEASE))

        assertEquals("1.0.0", repository.currentVersionName())
    }

    @Test
    fun `the download is written into the cache directory`() = runTest {
        val dataSource = FakeAppUpdateRemoteDataSource(release = Result.success(RELEASE))
        val repository = AppUpdateRepositoryImpl(
            remoteDataSource = dataSource,
            installation = FakeAppInstallation(),
            errorMapper = TEST_ERROR_MAPPER,
        )

        repository.downloadUpdate(DOWNLOAD_URL, onProgress = NO_PROGRESS)

        assertEquals(FakeAppInstallation.CACHE_DIR, dataSource.lastDestinationDir)
    }

    @Test
    fun `a failed download becomes a network failure`() = runTest {
        val repository = repositoryWith(
            release = Result.success(RELEASE),
            downloadFailure = IOException("offline"),
        )

        val result = repository.downloadUpdate(DOWNLOAD_URL, onProgress = NO_PROGRESS)

        assertInstanceOf(AppError.Network::class.java, result.errorOrNull())
    }

    @Test
    fun `installing hands the file to the installation`() {
        val installation = FakeAppInstallation()
        val repository = AppUpdateRepositoryImpl(
            remoteDataSource = FakeAppUpdateRemoteDataSource(release = Result.success(RELEASE)),
            installation = installation,
            errorMapper = TEST_ERROR_MAPPER,
        )

        repository.installUpdate(APK)

        assertEquals(APK, installation.installedFile)
    }

    @Test
    fun `opening a release page hands the url to the installation`() {
        val installation = FakeAppInstallation()
        val repository = AppUpdateRepositoryImpl(
            remoteDataSource = FakeAppUpdateRemoteDataSource(release = Result.success(RELEASE)),
            installation = installation,
            errorMapper = TEST_ERROR_MAPPER,
        )

        repository.openUrl(RELEASE.releaseUrl)

        assertEquals(RELEASE.releaseUrl, installation.openedUrl)
    }
}

private val NO_PROGRESS: (Long, Long?) -> Unit = { _, _ -> }

private val APK = File("app.apk")

private const val DOWNLOAD_URL = "https://example.com/a.apk"

private val RELEASE = ReleaseDto(
    tagName = "v1.2.3",
    title = "1.2.3",
    notes = "Notes",
    releaseUrl = "https://example.com/release",
    apkDownloadUrl = "https://example.com/a.apk",
)

private fun repositoryWith(
    release: Result<ReleaseDto>,
    downloadFailure: Throwable? = null,
): AppUpdateRepositoryImpl = AppUpdateRepositoryImpl(
    remoteDataSource = FakeAppUpdateRemoteDataSource(
        release = release,
        downloadFailure = downloadFailure,
    ),
    installation = FakeAppInstallation(),
    errorMapper = TEST_ERROR_MAPPER,
)

private class FakeAppUpdateRemoteDataSource(
    private val release: Result<ReleaseDto>,
    private val downloadFailure: Throwable? = null,
) : AppUpdateRemoteDataSource {
    var lastDestinationDir: File? = null
        private set

    override suspend fun latestRelease(currentVersionName: String): Result<ReleaseDto> = release

    override suspend fun releaseNotes(versionName: String): Result<String> = Result.success("")

    override suspend fun downloadApk(
        downloadUrl: String,
        destinationDir: File,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): Result<File> {
        lastDestinationDir = destinationDir
        return downloadFailure?.let { Result.failure(it) } ?: Result.success(APK)
    }
}

private class FakeAppInstallation : AppInstallation {
    var installedFile: File? = null
        private set
    var openedUrl: String? = null
        private set

    override fun currentVersionName(): String = "1.0.0"

    override fun cacheDirectory(): File = CACHE_DIR

    override fun install(apkFile: File) {
        installedFile = apkFile
    }

    override fun openUrl(url: String) {
        openedUrl = url
    }

    companion object {
        val CACHE_DIR: File = File("build/tmp/cache")
    }
}

private val TEST_ERROR_MAPPER = ErrorMapper(logger = SilentAppLogger)
