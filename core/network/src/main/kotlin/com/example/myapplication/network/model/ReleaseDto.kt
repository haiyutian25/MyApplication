package com.example.myapplication.network.model

/**
 * A release of the app as the publishing service describes it.
 *
 * This is a transport model: it mirrors the fields the service returns, and says nothing about
 * whether the release is newer than the installed build — that is a business rule and belongs to
 * the domain layer.
 */
data class ReleaseDto(
    val tagName: String,
    val title: String,
    val notes: String,
    val releaseUrl: String,
    val apkDownloadUrl: String? = null,
    val apkSizeBytes: Long? = null,
    val publishedAt: String = "",
)
