package com.example.myapplication.data.datasource.system.di

import android.content.Context
import com.example.myapplication.data.datasource.system.AppInstallation
import com.example.myapplication.data.datasource.system.AppUpdateInstaller
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides the installer that hands a downloaded build to the system.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppUpdateInstallerModule {
    @Provides
    @Singleton
    fun providesAppInstallation(
        @ApplicationContext context: Context,
    ): AppInstallation = AppUpdateInstaller(context = context)
}
