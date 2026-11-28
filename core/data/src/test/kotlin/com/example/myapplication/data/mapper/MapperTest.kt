package com.example.myapplication.data.mapper

import com.example.myapplication.domain.error.AppError
import com.example.myapplication.testing.SilentAppLogger
import com.example.myapplication.network.NetworkException
import com.example.myapplication.network.model.ReleaseDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test
import java.io.IOException

/**
 * The mapper that turns a published release into the app's business model.
 *
 * It is the seam between the transport model and everything above it, so what it does with the
 * version tag is the part worth testing: the business model must never carry the `v` the publishing
 * workflow puts in front of it.
 */
class AppUpdateMapperTest {

    @Test
    fun `the version is taken from the tag without its v prefix`() {
        val info = AppUpdateMapper.toAppUpdateInfo(RELEASE.copy(tagName = "v1.2.3"), "1.0.0")

        assertEquals("1.2.3", info.latestVersion)
    }

    @Test
    fun `a tag without a v prefix is used as it is`() {
        val info = AppUpdateMapper.toAppUpdateInfo(RELEASE.copy(tagName = "1.2.3"), "1.0.0")

        assertEquals("1.2.3", info.latestVersion)
    }

    @Test
    fun `an installed version is carried through as the current one`() {
        val info = AppUpdateMapper.toAppUpdateInfo(RELEASE, currentVersion = "0.9.9")

        assertEquals("0.9.9", info.currentVersion)
    }

    @Test
    fun `whether the release is an update is left undecided`() {
        // The rule lives in the domain layer, so the mapper must not pre-empt it.
        val info = AppUpdateMapper.toAppUpdateInfo(RELEASE.copy(tagName = "v9.9.9"), "1.0.0")

        assertEquals(false, info.hasUpdate)
    }

    @Test
    fun `an empty title falls back to the tag`() {
        val info = AppUpdateMapper.toAppUpdateInfo(
            RELEASE.copy(tagName = "v1.2.3", title = ""),
            "1.0.0",
        )

        assertEquals("v1.2.3", info.releaseTitle)
    }

    @Test
    fun `an empty tag falls back to the installed version`() {
        val info = AppUpdateMapper.toAppUpdateInfo(RELEASE.copy(tagName = ""), "1.0.0")

        assertEquals("1.0.0", info.latestVersion)
    }

    @Test
    fun `the download url and size are carried through`() {
        val info = AppUpdateMapper.toAppUpdateInfo(
            RELEASE.copy(apkDownloadUrl = "https://example.com/a.apk", apkSizeBytes = 1024L),
            "1.0.0",
        )

        assertEquals("https://example.com/a.apk", info.apkDownloadUrl)
        assertEquals(1024L, info.apkSizeBytes)
    }
}

/**
 * The mapper that turns whatever a wrapped library threw into the app's error model.
 *
 * It is the only place that knows about the transport library, so this is where "a 403 is not the
 * same as an offline device" is decided.
 */
class ErrorMapperTest {
    private val mapper = ErrorMapper(logger = SilentAppLogger)

    @Test
    fun `a refused request is an authentication error`() {
        val error = mapper.toAppError(NetworkException(statusCode = 403, message = "too many"))

        assertInstanceOf(AppError.Authentication::class.java, error)
    }

    @Test
    fun `a missing release is a business error`() {
        val error = mapper.toAppError(NetworkException(statusCode = 404, message = "gone"))

        assertInstanceOf(AppError.Business::class.java, error)
    }

    @Test
    fun `any other refused request is a network error`() {
        val error = mapper.toAppError(NetworkException(statusCode = 500, message = "boom"))

        assertInstanceOf(AppError.Network::class.java, error)
    }

    @Test
    fun `an io failure is a network error`() {
        val error = mapper.toAppError(IOException("offline"))

        assertInstanceOf(AppError.Network::class.java, error)
    }

    @Test
    fun `an invalid argument is a validation error`() {
        val error = mapper.toAppError(IllegalArgumentException("bad version"))

        assertInstanceOf(AppError.Validation::class.java, error)
    }

    @Test
    fun `anything else is unknown`() {
        val error = mapper.toAppError(IllegalStateException("unexpected"))

        assertInstanceOf(AppError.Unknown::class.java, error)
    }

    @Test
    fun `the failure of a library keeps its message for the log`() {
        val error = mapper.toAppError(IllegalStateException("unexpected"))

        assertEquals("unexpected", error.detail)
    }
}

private val RELEASE = ReleaseDto(
    tagName = "v1.2.3",
    title = "1.2.3",
    notes = "Notes",
    releaseUrl = "https://example.com/release",
    apkDownloadUrl = "https://example.com/a.apk",
    apkSizeBytes = 2048L,
    publishedAt = "2026-01-01T00:00:00Z",
)
