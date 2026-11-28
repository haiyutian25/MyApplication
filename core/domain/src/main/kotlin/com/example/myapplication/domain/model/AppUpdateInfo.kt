package com.example.myapplication.domain.model

/**
 * What the last check for a newer build of the app found.
 *
 * This is a business model: [hasUpdate] is decided by the business rule in
 * [com.example.myapplication.domain.rule.isVersionNewer], not by the source it came from.
 */
data class AppUpdateInfo(
    val currentVersion: String,
    val latestVersion: String,
    val hasUpdate: Boolean,
    val releaseTitle: String,
    val releaseNotes: String,
    val releaseUrl: String,
    val apkDownloadUrl: String? = null,
    val apkSizeBytes: Long? = null,
    val publishedAt: String = "",
)
