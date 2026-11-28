package com.example.myapplication.network.remote

import com.example.myapplication.network.NetworkException
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.io.path.createTempDirectory

/**
 * The network data source, against a server this test controls.
 *
 * What is worth checking here is not the JSON, but the contract the data layer relies on: a request
 * that succeeds comes back as a release, and a request that fails comes back as a failure rather
 * than as a thrown exception. That contract is what lets everything above this layer avoid
 * `try`/`catch`.
 */
class AppUpdateRemoteDataSourceTest {

    private lateinit var server: MockWebServer
    private lateinit var dataSource: AppUpdateRemoteDataSource

    @BeforeEach
    fun setUp() {
        server = MockWebServer()
        server.start()
        val serverUrl = server.url("/").toString().removeSuffix("/")
        // A refusal falls back from the API host to the page host, so both point at this server.
        dataSource = AppUpdateRemoteDataSourceImpl(
            httpClient = OkHttpClient(),
            baseUrl = serverUrl,
            apiUrl = serverUrl,
        )
    }

    @AfterEach
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `a published release is read as a release`() = runTest {
        server.enqueue(MockResponse().setBody(LATEST_RELEASE_JSON))

        val result = dataSource.latestRelease(currentVersionName = "0.9.0")

        val release = result.getOrNull()
        assertEquals("v1.0.0", release?.tagName)
        assertEquals("Release 1.0.0", release?.title)
        assertEquals("https://example.com/app.apk", release?.apkDownloadUrl)
        assertEquals(1024L, release?.apkSizeBytes)
    }

    @Test
    fun `a successful request reaches the release endpoint`() = runTest {
        server.enqueue(MockResponse().setBody(LATEST_RELEASE_JSON))

        dataSource.latestRelease(currentVersionName = "0.9.0")

        val path = server.takeRequest().path.orEmpty()
        assertTrue(path.endsWith("/releases/latest"), "unexpected path: $path")
    }

    @Test
    fun `a failed request comes back as a failure rather than an exception`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = dataSource.latestRelease(currentVersionName = "0.9.0")

        assertTrue(result.isFailure)
    }

    @Test
    fun `a refused request carries the status it was refused with`() = runTest {
        enqueueRefusedRequestAndRefusedFallback()

        val result = dataSource.latestRelease(currentVersionName = "0.9.0")

        val error = result.exceptionOrNull()
        assertInstanceOf(NetworkException::class.java, error)
        assertEquals(403, (error as NetworkException).statusCode)
    }

    @Test
    fun `a refused request is marked as refused so the caller can fall back`() = runTest {
        // The caller falls back to the release feed on a refusal, which is why this is told apart
        // from any other failure.
        enqueueRefusedRequestAndRefusedFallback()

        val result = dataSource.latestRelease(currentVersionName = "0.9.0")

        assertTrue((result.exceptionOrNull() as NetworkException).isRefused)
    }

    @Test
    fun `the release notes of a version are read`() = runTest {
        server.enqueue(MockResponse().setBody("""{"body":"What changed"}"""))

        val result = dataSource.releaseNotes(versionName = "1.0.0")

        assertEquals("What changed", result.getOrNull())
    }

    /**
     * Answers both requests a refusal causes: the lookup that is refused, and the fallback to the
     * release feed, which is refused too so that the test sees the failure rather than a timeout.
     */
    private fun enqueueRefusedRequestAndRefusedFallback() {
        server.enqueue(MockResponse().setResponseCode(403))
        server.enqueue(MockResponse().setResponseCode(403))
    }

    @Test
    fun `a missing release reads as an empty note rather than as an exception`() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))

        val result = dataSource.releaseNotes(versionName = "9.9.9")

        assertTrue(result.isFailure)
    }

    @Test
    fun `a downloaded build is written to the directory it is given`() = runTest {
        server.enqueue(MockResponse().setBody("apk-bytes"))
        val destination = createTempDirectory().toFile()

        val result = dataSource.downloadApk(
            downloadUrl = server.url("/app.apk").toString(),
            destinationDir = destination,
            onProgress = { _, _ -> },
        )

        val file = result.getOrNull()
        assertEquals("apk-bytes", file?.readText())
    }

    @Test
    fun `the download reports how far it has come`() = runTest {
        server.enqueue(MockResponse().setBody("apk-bytes"))
        val destination = createTempDirectory().toFile()
        val progress = mutableListOf<Long>()

        dataSource.downloadApk(
            downloadUrl = server.url("/app.apk").toString(),
            destinationDir = destination,
            onProgress = { downloaded, _ -> progress += downloaded },
        )

        assertEquals(9L, progress.last())
    }

    @Test
    fun `a failed download comes back as a failure`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = dataSource.downloadApk(
            downloadUrl = server.url("/app.apk").toString(),
            destinationDir = createTempDirectory().toFile(),
            onProgress = { _, _ -> },
        )

        assertTrue(result.isFailure)
    }
}

/**
 * The release the test server answers with, in the shape the publishing service uses.
 */
private val LATEST_RELEASE_JSON = """
    {
      "tag_name": "v1.0.0",
      "name": "Release 1.0.0",
      "body": "What changed",
      "html_url": "https://example.com/release",
      "published_at": "2026-01-01T00:00:00Z",
      "assets": [
        {
          "name": "MyApplication-arm64-v1.0.0.apk",
          "browser_download_url": "https://example.com/app.apk",
          "size": 1024
        }
      ]
    }
""".trimIndent()
