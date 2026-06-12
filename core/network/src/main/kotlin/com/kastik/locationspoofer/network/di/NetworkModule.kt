package com.kastik.locationspoofer.network.di

import com.google.maps.places.v1.PlacesGrpcKt
import com.google.maps.routing.v2.RoutesGrpcKt
import com.kastik.locationspoofer.network.datasource.PlacesRemoteDataSource
import com.kastik.locationspoofer.network.datasource.PlacesRemoteDataSourceImpl
import com.kastik.locationspoofer.network.datasource.RoutesRemoteDataSource
import com.kastik.locationspoofer.network.datasource.RoutesRemoteDataSourceImpl
import com.kastik.locationspoofer.network.interceptor.FieldMaskInterceptor
import com.kastik.locationspoofer.network.interceptor.KeyInterceptor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.grpc.ClientInterceptors
import io.grpc.ManagedChannelBuilder
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    internal abstract fun bindPlacesRemoteDataSource(impl: PlacesRemoteDataSourceImpl): PlacesRemoteDataSource

    @Binds
    internal abstract fun bindRoutesRemoteDataSource(impl: RoutesRemoteDataSourceImpl): RoutesRemoteDataSource

}
