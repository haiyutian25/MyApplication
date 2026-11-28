package com.example.myapplication.data.repository.userpreferences.di

import com.example.myapplication.data.datasource.disk.UserPreferencesDiskSource
import com.example.myapplication.data.repository.userpreferences.UserPreferencesRepositoryImpl
import com.example.myapplication.domain.repository.UserPreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Provides the domain's [UserPreferencesRepository] to the dependency injection graph. The
 * implementation is constructed here so that it may not be injected by accident, and so that
 * everything above the data layer depends on the interface.
 *
 * The stored values are read once here, before the repository is handed out, and passed in as its
 * starting state. The store can only be read from a coroutine, so the read is blocking: it happens
 * once, on the graph being built, and it is what lets the first frame of the app be drawn in the
 * theme the user chose. Without it the theme would not be known when the launch draws itself, and
 * the launch would draw itself in the system's mode and then switch.
 */
@Module
@InstallIn(SingletonComponent::class)
object UserPreferencesRepositoryModule {
    @Provides
    @Singleton
    fun providesUserPreferencesRepository(
        userPreferencesDiskSource: UserPreferencesDiskSource,
    ): UserPreferencesRepository = runBlocking {
        UserPreferencesRepositoryImpl(
            userPreferencesDiskSource = userPreferencesDiskSource,
            initialAppTheme = userPreferencesDiskSource.appTheme.first(),
            initialIsFirstLaunch = userPreferencesDiskSource.isFirstLaunch.first(),
        )
    }
}
