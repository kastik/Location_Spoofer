package com.kastik.locationspoofer.network.di

import com.google.maps.places.v1.PlacesGrpcKt
import com.google.maps.routing.v2.RoutesGrpcKt
import com.kastik.locationspoofer.network.interceptor.FieldMaskInterceptor
import com.kastik.locationspoofer.network.interceptor.KeyInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.grpc.ClientInterceptors
import io.grpc.ManagedChannelBuilder
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkReleaseModule {

    companion object {

        @Provides
        @Singleton
        fun providePlacesStub(
            keyInterceptor: KeyInterceptor,
            fieldMaskInterceptor: FieldMaskInterceptor,
        ): PlacesGrpcKt.PlacesCoroutineStub {

            val channel = ManagedChannelBuilder
                .forTarget("places.googleapis.com:443")
                .useTransportSecurity()
                .build()

            val interceptedChannel = ClientInterceptors.intercept(
                channel,
                keyInterceptor,
                fieldMaskInterceptor,
            )

            return PlacesGrpcKt.PlacesCoroutineStub(interceptedChannel)
        }

        @Provides
        @Singleton
        fun provideRoutesStub(
            keyInterceptor: KeyInterceptor,
            fieldMaskInterceptor: FieldMaskInterceptor,
        ): RoutesGrpcKt.RoutesCoroutineStub {

            val channel = ManagedChannelBuilder
                .forTarget("routes.googleapis.com:443")
                .useTransportSecurity()
                .build()

            val interceptedChannel = ClientInterceptors.intercept(
                channel,
                keyInterceptor,
                fieldMaskInterceptor,
            )

            return RoutesGrpcKt.RoutesCoroutineStub(interceptedChannel)
        }
    }
}
