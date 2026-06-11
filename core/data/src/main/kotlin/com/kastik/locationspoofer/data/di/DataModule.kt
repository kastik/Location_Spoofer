package com.kastik.locationspoofer.data.di

import com.kastik.locationspoofer.data.repository.LocationRepositoryImpl
import com.kastik.locationspoofer.data.repository.PlacesRepositoryImpl
import com.kastik.locationspoofer.data.repository.RoutesRepositoryImpl
import com.kastik.locationspoofer.data.repository.UserPreferencesRepositoryImpl
import com.kastik.locationspoofer.domain.repository.LocationRepository
import com.kastik.locationspoofer.domain.repository.PlacesRepository
import com.kastik.locationspoofer.domain.repository.RoutesRepository
import com.kastik.locationspoofer.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    internal abstract fun bindPlacesRepository(impl: PlacesRepositoryImpl): PlacesRepository

    @Binds
    internal abstract fun bindRoutesRepository(impl: RoutesRepositoryImpl): RoutesRepository

    @Binds
    internal abstract fun bindLocationRepository(impl: LocationRepositoryImpl): LocationRepository

    @Binds
    internal abstract fun bindUserPreferencesRepository(impl: UserPreferencesRepositoryImpl): UserPreferencesRepository
}
