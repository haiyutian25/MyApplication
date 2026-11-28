package com.example.myapplication.domain.rule

/**
 * Whether the published version [latest] is newer than the installed [current].
 *
 * Both are compared as dot-separated integers, ignoring any pre-release suffix, so that `0.2` is
 * newer than `0.1.9` and `1.0.0` is not newer than `1.0.0-beta.2`. A blank version is never newer
 * than anything, which is what a failed check looks like.
 */
fun isVersionNewer(latest: String, current: String): Boolean {
    if (latest.isBlank() || current.isBlank()) return false

    val latestParts = latest.numericParts()
    val currentParts = current.numericParts()
    val partCount = maxOf(latestParts.size, currentParts.size)

    for (index in 0 until partCount) {
        val latestPart = latestParts.getOrElse(index) { 0 }
        val currentPart = currentParts.getOrElse(index) { 0 }
        if (latestPart != currentPart) return latestPart > currentPart
    }
    return false
}

/**
 * The leading digits of each dot-separated part of the version, as numbers.
 */
private fun String.numericParts(): List<Int> = split('.')
    .mapNotNull { part -> part.takeWhile { it.isDigit() }.toIntOrNull() }
