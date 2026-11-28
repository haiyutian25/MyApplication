package com.example.myapplication.data.repository.appupdate.di

import com.example.myapplication.data.datasource.system.AppInstallation
import com.example.myapplication.data.mapper.ErrorMapper
import com.example.myapplication.data.repository.appupdate.AppUpdateRepositoryImpl
import com.example.myapplication.domain.repository.AppUpdateRepository
import com.example.myapplication.network.remote.AppUpdateRemoteDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides the domain's [AppUpdateRepository] to the dependency injection graph, constructed from
 * the network data source and the system installer.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppUpdateRepositoryModule {
    @Provides
    @Singleton
    fun providesAppUpdateRepository(
        remoteDataSource: AppUpdateRemoteDataSource,
        installation: AppInstallation,
        errorMapper: ErrorMapper,
    ): AppUpdateRepository = AppUpdateRepositoryImpl(
        remoteDataSource = remoteDataSource,
        installation = installation,
        errorMapper = errorMapper,
    )
}
