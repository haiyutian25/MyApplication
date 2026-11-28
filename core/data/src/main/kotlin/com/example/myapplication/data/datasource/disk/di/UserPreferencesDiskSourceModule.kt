package com.example.myapplication.data.datasource.disk.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.myapplication.data.datasource.disk.UserPreferencesDiskSource
import com.example.myapplication.data.datasource.disk.UserPreferencesDiskSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private const val USER_PREFERENCES_NAME = "user_preferences"

/**
 * Provides the [UserPreferencesDiskSource] to the dependency injection graph. The associated
 * implementation is manually constructed so that it may not be injected by accident.
 *
 * The store itself is provided as well, and as a singleton: DataStore keeps an in-memory cache and
 * a lock over its file, so two instances over the same file — which is what creating it per
 * injection would produce — would fail on the second write.
 */
@Module
@InstallIn(SingletonComponent::class)
object UserPreferencesDiskSourceModule {

    @Provides
    @Singleton
    fun providesUserPreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create {
        context.preferencesDataStoreFile(name = USER_PREFERENCES_NAME)
    }

    @Provides
    @Singleton
    fun providesUserPreferencesDiskSource(
        dataStore: DataStore<Preferences>,
    ): UserPreferencesDiskSource = UserPreferencesDiskSourceImpl(dataStore = dataStore)
}
