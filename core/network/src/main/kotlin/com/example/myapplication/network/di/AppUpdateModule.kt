package com.example.myapplication.network.di

import com.example.myapplication.network.remote.AppUpdateRemoteDataSource
import com.example.myapplication.network.remote.AppUpdateRemoteDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient

/**
 * Provides the app's shared HTTP client, and the data source that reads the published releases of
 * the app.
 *
 * The data source is constructed here rather than bound, because two of its arguments are plain
 * strings — the hosts the releases are read from — and a string cannot be resolved from the graph
 * on its own. Constructing it here also keeps the hosts from becoming injectable anywhere else,
 * where they would mean nothing.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object AppUpdateModule {

    /**
     * The HTTP client used to check for and download app updates.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder().build()

    /**
     * Reads the published releases of the app, from the hosts the app is published on.
     */
    @Provides
    @Singleton
    fun provideAppUpdateRemoteDataSource(
        httpClient: OkHttpClient,
    ): AppUpdateRemoteDataSource = AppUpdateRemoteDataSourceImpl(httpClient = httpClient)
}
