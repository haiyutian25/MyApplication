package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.error.AppError
import com.example.myapplication.domain.error.AppResult
import com.example.myapplication.domain.error.dataOrNull
import com.example.myapplication.domain.error.errorOrNull
import com.example.myapplication.domain.model.AppUpdateInfo
import com.example.myapplication.domain.repository.AppUpdateRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test
import java.io.File

/**
 * The update check on its own.
 *
 * The repository says what the newest published version is; deciding whether that is an update of
 * the installed build is the rule this case exists for, so every test here is about that decision.
 */
class CheckForAppUpdateUseCaseTest {

    @Test
    fun `a newer published build is reported as an update`() = runTest {
        val repository = FakeAppUpdateRepository(
            release = RELEASE.copy(latestVersion = "1.1.0"),
            currentVersion = "1.0.0",
        )

        val result = CheckForAppUpdateUseCase(repository)()

        assertInstanceOf(AppResult.Success::class.java, result)
        assertEquals(true, result.dataOrNull()?.hasUpdate)
    }

    @Test
    fun `the installed build is not an update of itself`() = runTest {
        val repository = FakeAppUpdateRepository(
            release = RELEASE.copy(latestVersion = "1.0.0"),
            currentVersion = "1.0.0",
        )

        val result = CheckForAppUpdateUseCase(repository)()

        assertInstanceOf(AppResult.Success::class.java, result)
        assertEquals(false, result.dataOrNull()?.hasUpdate)
    }

    @Test
    fun `an older published build is not an update`() = runTest {
        val repository = FakeAppUpdateRepository(
            release = RELEASE.copy(latestVersion = "0.9.0"),
            currentVersion = "1.0.0",
        )

        val result = CheckForAppUpdateUseCase(repository)()

        assertInstanceOf(AppResult.Success::class.java, result)
        assertEquals(false, result.dataOrNull()?.hasUpdate)
    }

    @Test
    fun `a failed lookup is passed on as a failure`() = runTest {
        val error = AppError.Network(detail = "offline")
        val repository = FakeAppUpdateRepository(failure = error)

        val result = CheckForAppUpdateUseCase(repository)()

        assertInstanceOf(AppResult.Failure::class.java, result)
        assertEquals(error, result.errorOrNull())
    }

    @Test
    fun `the comparison is made against the installed version the repository reports`() = runTest {
        // The published version is the same number as the installed one, so the only way this can
        // be an update is if the case compared it against something else.
        val repository = FakeAppUpdateRepository(
            release = RELEASE.copy(latestVersion = "2.0.0"),
            currentVersion = "2.0.0",
        )

        val result = CheckForAppUpdateUseCase(repository)()

        assertInstanceOf(AppResult.Success::class.java, result)
        assertEquals("2.0.0", result.dataOrNull()?.currentVersion)
        assertEquals(false, result.dataOrNull()?.hasUpdate)
    }
}

/**
 * The download case: it refuses to download what has not been found, and it installs what it did
 * download. Both of those are the reason the two steps are one case.
 */
class DownloadAppUpdateUseCaseTest {

    @Test
    fun `an update without a download url fails as a business error`() = runTest {
        val repository = FakeAppUpdateRepository()
        val updateWithoutUrl = RELEASE.copy(apkDownloadUrl = null)

        val result = DownloadAppUpdateUseCase(repository)(updateWithoutUrl, NO_PROGRESS)

        assertInstanceOf(AppError.Business::class.java, result.errorOrNull())
        assertEquals(0, repository.installCount)
    }

    @Test
    fun `no update at all fails as a business error`() = runTest {
        val repository = FakeAppUpdateRepository()

        val result = DownloadAppUpdateUseCase(repository)(info = null, onProgress = NO_PROGRESS)

        assertInstanceOf(AppError.Business::class.java, result.errorOrNull())
    }

    @Test
    fun `a downloaded build is handed to the installer`() = runTest {
        val repository = FakeAppUpdateRepository()

        val result = DownloadAppUpdateUseCase(repository)(info = RELEASE, onProgress = NO_PROGRESS)

        assertInstanceOf(AppResult.Success::class.java, result)
        assertEquals(1, repository.installCount)
    }

    @Test
    fun `a failed download is not installed`() = runTest {
        val error = AppError.Network(detail = "offline")
        val repository = FakeAppUpdateRepository(downloadFailure = error)

        val result = DownloadAppUpdateUseCase(repository)(info = RELEASE, onProgress = NO_PROGRESS)

        assertInstanceOf(AppResult.Failure::class.java, result)
        assertEquals(0, repository.installCount)
    }
}

private val NO_PROGRESS: (Long, Long?) -> Unit = { _, _ -> }

private val RELEASE = AppUpdateInfo(
    currentVersion = "1.0.0",
    latestVersion = "1.1.0",
    hasUpdate = false,
    releaseTitle = "v1.1.0",
    releaseNotes = "Notes",
    releaseUrl = "https://example.com/release",
    apkDownloadUrl = "https://example.com/app.apk",
)

private class FakeAppUpdateRepository(
    private val release: AppUpdateInfo = RELEASE,
    private val currentVersion: String = "1.0.0",
    private val failure: AppError? = null,
    private val downloadFailure: AppError? = null,
) : AppUpdateRepository {
    var installCount: Int = 0
        private set

    override fun currentVersionName(): String = currentVersion

    override suspend fun fetchLatestRelease(currentVersionName: String): AppResult<AppUpdateInfo> =
        failure?.let { AppResult.Failure(error = it) }
            ?: AppResult.Success(data = release.copy(currentVersion = currentVersionName))

    override suspend fun downloadUpdate(
        downloadUrl: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): AppResult<File> = downloadFailure?.let { AppResult.Failure(error = it) }
        ?: AppResult.Success(data = File("app.apk"))

    override fun installUpdate(apkFile: File) {
        installCount++
    }

    override fun openUrl(url: String) = Unit
}
