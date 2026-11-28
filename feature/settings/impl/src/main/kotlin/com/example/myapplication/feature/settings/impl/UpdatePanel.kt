package com.example.myapplication.feature.settings.impl

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.error.AppError
import com.example.myapplication.feature.settings.impl.update.UpdateState
import com.example.myapplication.ui.platform.components.SettingsGroup
import com.example.myapplication.ui.platform.components.SettingsGroupRow
import com.example.myapplication.ui.platform.theme.MyApplicationTheme

/**
 * The panel that holds the entry that checks for a newer build of the app, which the about screen
 * shows under what the app is. It carries no title: on that screen it has nothing to introduce it
 * to, and says what it is by itself.
 */
@Composable
internal fun UpdatePanel(
    state: UpdateState,
    onUpdateClick: () -> Unit,
) {
    SettingsGroup {
        UpdateEntry(state = state, onClick = onUpdateClick)
    }
}

/**
 * The entry that checks the published releases of the app for a newer build and, once one is found,
 * downloads it and hands it to the system installer.
 *
 * A single row does both: its first press runs the check, and a press after a newer build was found
 * downloads it. What the row shows at its end follows the same state, so the row says what the next
 * press will do.
 */
@Composable
internal fun UpdateEntry(
    state: UpdateState,
    onClick: () -> Unit,
) {
    SettingsGroupRow(
        icon = Icons.Outlined.Info,
        title = stringResource(id = R.string.settings_check_updates),
        onClick = onClick,
        trailingContent = {
            Text(
                text = state.entryLabel(),
                style = MyApplicationTheme.typography.bodyMedium,
                color = MyApplicationTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

/**
 * What the update entry shows at its end: the version of the installed app, or that the check its
 * last press started is still running.
 */
@Composable
@ReadOnlyComposable
private fun UpdateState.entryLabel(): String = if (isChecking) {
    stringResource(id = R.string.update_checking)
} else {
    "v$currentVersion"
}

/**
 * What to say about a failure, said in the terms of its kind rather than of the library that
 * reported it.
 *
 * This is the presentation layer's half of the error model: the data layer decided what kind of
 * failure it was, and this decides what that means to the person reading it. A failure of a kind
 * the app knows nothing better about falls back to whatever detail the error carries, and then to
 * a plain statement that the update did not complete.
 */
@Composable
@ReadOnlyComposable
private fun AppError.describe(): String = when (this) {
    is AppError.Network, is AppError.Database -> stringResource(
        id = if (this is AppError.Database) {
            R.string.update_failed_database
        } else {
            R.string.update_failed_network
        },
    )
    is AppError.Authentication -> stringResource(id = R.string.update_failed_authentication)
    is AppError.Business -> stringResource(id = R.string.update_failed_business)
    is AppError.Validation -> stringResource(id = R.string.update_failed_validation)
    is AppError.Unknown -> detail ?: stringResource(id = R.string.update_failed_unexplained)
}

/**
 * The dialog the check opens, which is where the update is offered: it shows the release notes of
 * the newer build and only downloads it once the user asks for it, or says that the installed build
 * is the newest one, or reports why the check or the download failed.
 */
@Suppress("LongMethod") // The dialog is one layout: what it says, the progress and its actions.
@Composable
internal fun UpdateDialog(
    state: UpdateState,
    onDownload: () -> Unit,
    onOpenRelease: () -> Unit,
    onDismiss: () -> Unit,
) {
    val info = state.info
    val title: String
    val message: String
    when {
        state.error != null -> {
            title = stringResource(id = R.string.update_failed_title)
            message = state.error.describe()
        }
        info == null -> return
        info.hasUpdate -> {
            title = stringResource(id = R.string.update_available_title, info.latestVersion)
            message = info.releaseNotes.ifBlank { info.releaseTitle }
        }
        else -> {
            title = stringResource(id = R.string.update_up_to_date_title)
            message = stringResource(id = R.string.update_up_to_date_message, info.currentVersion)
        }
    }

    val canDownload = info != null && info.hasUpdate && info.apkDownloadUrl != null

    AlertDialog(
        onDismissRequest = onDismiss,
        // The dialog belongs to the page it is opened from, so it takes the page background rather
        // than the container colour Material picks for dialogs (surfaceContainerHigh), and no
        // tonal elevation so that the colour stays exactly the one the pages use.
        containerColor = MyApplicationTheme.colorScheme.background,
        tonalElevation = 0.dp,
        title = { Text(text = title) },
        text = {
            Column {
                Text(text = message)
                if (state.isDownloading) {
                    LinearProgressIndicator(
                        progress = { state.downloadProgress ?: 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.update_downloading),
                        style = MyApplicationTheme.typography.bodySmall,
                        color = MyApplicationTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            if (canDownload) {
                TextButton(
                    onClick = onDownload,
                    enabled = !state.isDownloading,
                ) {
                    Text(text = stringResource(id = R.string.update_download))
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(id = R.string.update_dismiss))
                }
            }
        },
        dismissButton = {
            if (canDownload) {
                TextButton(onClick = onOpenRelease) {
                    Text(text = stringResource(id = R.string.update_open_release))
                }
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(id = R.string.update_dismiss))
                }
            }
        },
    )
}
