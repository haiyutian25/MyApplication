package com.example.myapplication.data.datasource.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

/**
 * Hands a downloaded build of the app to the system installer.
 *
 * The installer runs outside the app, so the build is shared with it through the app's
 * [FileProvider] rather than by its path: the system can read the one file it is given, and nothing
 * else of the app's storage.
 */
class AppUpdateInstaller @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppInstallation {

    override fun install(apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    override fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    override fun currentVersionName(): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }.getOrDefault("")

    override fun cacheDirectory(): File = File(context.cacheDir, "updates").apply { mkdirs() }
}
