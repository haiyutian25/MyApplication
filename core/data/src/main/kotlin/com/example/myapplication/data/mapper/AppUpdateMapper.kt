package com.example.myapplication.data.mapper

import com.example.myapplication.domain.model.AppUpdateInfo
import com.example.myapplication.network.model.ReleaseDto

/**
 * Turns a published release, as the service describes it, into the app's business model.
 *
 * The transport model carries the version as a tag (`v0.0.1-beta.9`); the business model carries
 * the version alone, and whether it is an update is decided by the domain layer.
 */
object AppUpdateMapper {

    /**
     * The business model of [release], as an update of [currentVersion].
     */
    fun toAppUpdateInfo(release: ReleaseDto, currentVersion: String): AppUpdateInfo = AppUpdateInfo(
        currentVersion = currentVersion,
        latestVersion = release.tagName.versionWithoutPrefix().ifBlank { currentVersion },
        // Whether this is an update is a business rule, so it is left to the domain layer to
        // decide; the transport layer only reports that it found a release.
        hasUpdate = false,
        releaseTitle = release.title.ifBlank { release.tagName },
        releaseNotes = release.notes,
        releaseUrl = release.releaseUrl,
        apkDownloadUrl = release.apkDownloadUrl,
        apkSizeBytes = release.apkSizeBytes,
        publishedAt = release.publishedAt,
    )

    /**
     * The version a release tag names, without the `v` the publishing workflow puts in front of it.
     */
    private fun String.versionWithoutPrefix(): String = removePrefix(prefix = "v").trim()
}
