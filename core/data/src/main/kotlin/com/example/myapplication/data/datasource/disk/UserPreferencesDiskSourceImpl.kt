package com.example.myapplication.data.datasource.disk

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.myapplication.domain.model.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val KEY_FIRST_LAUNCH = booleanPreferencesKey("isFirstLaunch")
private val KEY_APP_THEME = stringPreferencesKey("appTheme")

/**
 * The default implementation of [UserPreferencesDiskSource], over DataStore.
 *
 * DataStore is read and written from a coroutine rather than from the caller's thread, which is why
 * both reads and writes are suspend: a write completes when the value is on disk, not when it was
 * handed to the store.
 *
 * A read that fails — a corrupted file, a file system that cannot be read — is reported as the
 * default rather than as an exception. A preference has a value that is correct when nothing has
 * been written yet, so failing to read it is indistinguishable from it never having been written,
 * and the app is better off starting with the defaults than not starting at all.
 */
class UserPreferencesDiskSourceImpl(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesDiskSource {

    override val isFirstLaunch: Flow<Boolean> = dataStore.readSafely { preferences ->
        preferences[KEY_FIRST_LAUNCH] ?: true
    }

    override val appTheme: Flow<AppTheme> = dataStore.readSafely { preferences ->
        preferences[KEY_APP_THEME]
            ?.let { storedValue -> AppTheme.entries.firstOrNull { it.name == storedValue } }
            ?: AppTheme.DEFAULT
    }

    override suspend fun markFirstLaunchComplete() {
        dataStore.edit { preferences -> preferences[KEY_FIRST_LAUNCH] = false }
    }

    override suspend fun setAppTheme(appTheme: AppTheme) {
        dataStore.edit { preferences -> preferences[KEY_APP_THEME] = appTheme.name }
    }

    /**
     * Reads the store, falling back to the value it has when nothing has been written.
     */
    private fun <T> DataStore<Preferences>.readSafely(
        defaultValue: (Preferences) -> T,
    ): Flow<T> = data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map(defaultValue)
}
