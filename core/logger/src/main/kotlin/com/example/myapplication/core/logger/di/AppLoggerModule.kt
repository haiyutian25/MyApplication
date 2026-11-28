package com.example.myapplication.core.logger.di

import com.example.myapplication.core.logger.AppLogger
import com.example.myapplication.core.logger.TimberAppLogger
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides the app's logger. Only the interface is bound: the rest of the app depends on what it
 * may write, not on how it is written.
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AppLoggerModule {
    @Binds
    @Singleton
    internal abstract fun bindAppLogger(impl: TimberAppLogger): AppLogger
}
