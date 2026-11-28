package com.example.myapplication.data.datasource.system

import java.io.File

/**
 * The parts of the app's own installation that the data layer needs.
 *
 * The repository talks to this rather than to [AppUpdateInstaller] directly: the installer needs an
 * Android `Context`, and a repository that depends on it could not be tested without a device. The
 * interface says what the repository needs, and the Android implementation is the one that knows
 * how to get it.
 */
interface AppInstallation {
    /**
     * The version name of the installed build, as the manifest declares it.
     */
    fun currentVersionName(): String

    /**
     * The directory a downloaded build is kept in until it is installed.
     */
    fun cacheDirectory(): File

    /**
     * Opens the system installer on [apkFile].
     */
    fun install(apkFile: File)

    /**
     * Opens [url] outside the app, in whatever handles it.
     */
    fun openUrl(url: String)
}
