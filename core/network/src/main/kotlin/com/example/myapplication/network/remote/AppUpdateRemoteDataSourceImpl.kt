// This file is an upstream copy and is kept as it is: the style rules of this project are waived
// for it so that it stays identical to the source it is copied from.
@file:Suppress(
    "MagicNumber",
    "MaxLineLength",
    "NestedBlockDepth",
    "NoUnusedImports",
    "StringTemplate",
    "UndocumentedPublicClass",
)

package com.example.myapplication.network.remote

import com.example.myapplication.network.NetworkException
import com.example.myapplication.network.model.ReleaseDto
import com.example.myapplication.core.result.runSafely
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

/**
 * 太墟 · 应用版本更新数据源 (GitHub Releases API)
 *
 * Reads the published releases of the app and downloads them. It returns raw transport models and
 * `Result`s; deciding what a release means for the installed build is left to the domain layer.
 */
class AppUpdateRemoteDataSourceImpl @Inject constructor(
    private val httpClient: OkHttpClient,
    /**
     * Where the published releases are read from. It is a constructor parameter rather than a
     * constant so that a test can point it at a server it controls, and so that a fork publishing
     * its own builds can point it somewhere else without touching this class.
     */
    private val baseUrl: String = GITHUB_REPO_URL,
    /**
     * The host the release API is on. It is separate from [baseUrl] because the service puts its
     * API on a different host from the pages it serves.
     */
    private val apiUrl: String = GITHUB_API_URL,
) : AppUpdateRemoteDataSource {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    companion object {
        const val GITHUB_REPO = "haiyutian25/MyApplication"
        const val GITHUB_REPO_URL = "https://github.com/haiyutian25/MyApplication"
        const val GITHUB_API_URL = "https://api.github.com"
        private const val RELEASES_API_PATH = "/repos/haiyutian25/MyApplication/releases/latest"

        /**
         * 发布信息流：与 API 返回同一个 tag，但不按 IP 计数
         */
        private const val RELEASES_FEED_PATH = "/haiyutian25/MyApplication/releases.atom"

        /**
         * 发布工作流给 APK 资产取的名字，后面接 tag
         */
        private const val APK_ASSET_PREFIX = "MyApplication-arm64-"

        /**
         * How long a lookup of the published releases may take before it is abandoned.
         *
         * OkHttp's own timeouts bound a single socket read; this bounds the whole request, so that
         * a server that keeps the connection alive without ever finishing still ends.
         */
        private const val LOOKUP_TIMEOUT_MILLIS = 15_000L

        /**
         * The size of the chunk the download is copied in.
         */
        private const val COPY_BUFFER_BYTES = 32 * 1024
    }

    /**
     * 向 GitHub 请求最新 Release 信息
     */
    override suspend fun latestRelease(currentVersionName: String): Result<ReleaseDto> =
        withContext(Dispatchers.IO) {
            // GitHub 的接口未认证时按 IP 每小时只放行 60 次，共用出口地址的用户很容易用完，
            // 用完就返回 403。信息流带着同一个 tag，且不计数，所以 403 时改从信息流取，
            // 而不是把“次数用完”当成“连不上”报给用户。
            runSafely {
                withTimeout(LOOKUP_TIMEOUT_MILLIS) { requestLatestRelease(currentVersionName) }
            }.recoverCatching { error ->
                val isRefused = (error as? NetworkException)?.isRefused == true
                if (isRefused) {
                    withTimeout(LOOKUP_TIMEOUT_MILLIS) { latestReleaseFromFeed() }
                } else {
                    throw error
                }
            }
        }

    /**
     * 从发布信息流读取最新 tag
     */
    private fun latestReleaseFromFeed(): ReleaseDto {
        val request = Request.Builder()
            .url(baseUrl + RELEASES_FEED_PATH)
            .header("User-Agent", "MyApplication")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw NetworkException(statusCode = response.code, message = "GitHub 响应错误 HTTP ${response.code}")
            }
            val feed = response.body.string()
            val releaseUrl = Regex("<link[^>]+href=\"([^\"]+/releases/tag/[^\"]+)\"")
                .find(feed)
                ?.groupValues
                ?.get(1)
                ?: throw NetworkException(message = "更新信息无法解析")
            val tagName = releaseUrl.substringAfter("/releases/tag/")

            return ReleaseDto(
                tagName = tagName,
                title = tagName,
                notes = "",
                releaseUrl = releaseUrl,
                apkDownloadUrl = "$baseUrl/releases/download/$tagName/$APK_ASSET_PREFIX$tagName.apk",
                apkSizeBytes = null,
                publishedAt = "",
            )
        }
    }

    /**
     * 向 GitHub 接口请求最新 Release
     */
    private fun requestLatestRelease(currentVersionName: String): ReleaseDto {
        val request = Request.Builder()
            .url(apiUrl + RELEASES_API_PATH)
            .header("Accept", "application/vnd.github.v3+json")
            .header("User-Agent", "MyApplication/$currentVersionName")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw NetworkException(statusCode = response.code, message = "GitHub 响应错误 HTTP ${response.code}")
            }
            val body = response.body.string()
            val jsonElement = json.parseToJsonElement(body).jsonObject

            val tagName = jsonElement["tag_name"]?.jsonPrimitive?.content.orEmpty()
            val title = jsonElement["name"]?.jsonPrimitive?.content ?: tagName
            val bodyText = jsonElement["body"]?.jsonPrimitive?.content.orEmpty()
            val htmlUrl = jsonElement["html_url"]?.jsonPrimitive?.content ?: baseUrl
            val publishedAt = jsonElement["published_at"]?.jsonPrimitive?.content.orEmpty()

            // 查找 assets 中的 apk 文件
            var apkUrl: String? = null
            var apkSize: Long? = null
            val assets = jsonElement["assets"]?.jsonArray
            if (assets != null) {
                for (asset in assets) {
                    val assetObj = asset.jsonObject
                    val name = assetObj["name"]?.jsonPrimitive?.content.orEmpty()
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = assetObj["browser_download_url"]?.jsonPrimitive?.content
                        apkSize = assetObj["size"]?.jsonPrimitive?.longOrNull
                        break
                    }
                }
            }

            return ReleaseDto(
                tagName = tagName,
                title = title,
                notes = bodyText,
                releaseUrl = htmlUrl,
                apkDownloadUrl = apkUrl,
                apkSizeBytes = apkSize,
                publishedAt = publishedAt,
            )
        }
    }

    /**
     * 向 GitHub 请求指定版本（tag）的 Release 说明
     */
    override suspend fun releaseNotes(versionName: String): Result<String> =
        withContext(Dispatchers.IO) {
            runSafely {
                withTimeout(LOOKUP_TIMEOUT_MILLIS) {
                    requestReleaseNotes(versionName)
                }
            }
        }

    private fun requestReleaseNotes(versionName: String): String {
        // 整个版本号都是 tag 的一部分（v0.0.1-beta.8），截到 '-' 之前会查到一个不存在的
        // tag，接口只会回 404。
        val tag = if (versionName.startsWith("v")) versionName else "v$versionName"
        val request = Request.Builder()
            .url("$apiUrl/repos/$GITHUB_REPO/releases/tags/$tag")
            .header("Accept", "application/vnd.github.v3+json")
            .header("User-Agent", "MyApplication/$versionName")
            .get()
            .build()

        return httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw NetworkException(
                    statusCode = response.code,
                    message = "GitHub 响应错误 HTTP ${response.code}",
                )
            }
            val body = response.body.string()
            val jsonElement = json.parseToJsonElement(body).jsonObject
            jsonElement["body"]?.jsonPrimitive?.content.orEmpty()
        }
    }

    /**
     * 下载 APK 文件并报告下载进度
     *
     * The copy loop is blocking, so a coroutine timeout cannot interrupt it. Instead it checks for
     * cancellation between chunks, which is what lets the screen abandon a download it no longer
     * needs: reading the next chunk is where the loop would otherwise never look at the coroutine's
     * state again.
     */
    override suspend fun downloadApk(
        downloadUrl: String,
        destinationDir: File,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        runSafely {
            val request = Request.Builder()
                .url(downloadUrl)
                .get()
                .build()

            val response = httpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                throw NetworkException(
                    statusCode = response.code,
                    message = "下载失败 HTTP ${response.code}",
                )
            }

            val body = response.body
            val contentLength = body.contentLength().takeIf { it > 0 }
            destinationDir.mkdirs()
            val apkFile = File(destinationDir, "myapplication-latest.apk")
            if (apkFile.exists()) apkFile.delete()

            body.byteStream().use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(COPY_BUFFER_BYTES)
                    var downloaded = 0L
                    while (true) {
                        // Throws CancellationException as soon as the work is no longer wanted.
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress(downloaded, contentLength)
                    }
                    output.flush()
                }
            }

            apkFile
        }
    }
}
