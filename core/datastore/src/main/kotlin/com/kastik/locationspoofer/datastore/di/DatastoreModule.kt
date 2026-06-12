package com.kastik.locationspoofer.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.dataStoreFile
import com.kastik.locationspoofer.datastore.datasource.PlacesLocalDataSource
import com.kastik.locationspoofer.datastore.datasource.PlacesLocalDataSourceImpl
import com.kastik.locationspoofer.datastore.datasource.RoutesLocalDataSource
import com.kastik.locationspoofer.datastore.datasource.RoutesLocalDataSourceImpl
import com.kastik.locationspoofer.datastore.datasource.UserPreferencesLocalDataSource
import com.kastik.locationspoofer.datastore.datasource.UserPreferencesLocalDataSourceImpl
import com.kastik.locationspoofer.datastore.proto.SavedPlacesProto
import com.kastik.locationspoofer.datastore.proto.SavedRoutesProto
import com.kastik.locationspoofer.datastore.proto.UserPreferencesProto
import com.kastik.locationspoofer.datastore.serializer.SavedPlacesSerializer
import com.kastik.locationspoofer.datastore.serializer.SavedRouteSerializer
import com.kastik.locationspoofer.datastore.serializer.UserPreferencesSerializer
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DatastoreModule {

    @Binds
    internal abstract fun bindPlacesLocalDataSource(impl: PlacesLocalDataSourceImpl): PlacesLocalDataSource

    @Binds
    internal abstract fun bindRouteLocalDataSource(impl: RoutesLocalDataSourceImpl): RoutesLocalDataSource

    @Binds
    internal abstract fun bindUserPreferencesLocalDataSource(impl: UserPreferencesLocalDataSourceImpl): UserPreferencesLocalDataSource

    companion object {

        @Provides
        @Singleton
        fun providePlacesDataStore(@ApplicationContext context: Context): DataStore<SavedPlacesProto> {
            return DataStoreFactory.create(
                serializer = SavedPlacesSerializer,
                produceFile = { context.dataStoreFile("saved_places.pb") }
            )
        }

        @Provides
        @Singleton
        fun provideUserPreferencesDataStore(@ApplicationContext context: Context): DataStore<UserPreferencesProto> {
            return DataStoreFactory.create(
                serializer = UserPreferencesSerializer,
                produceFile = { context.dataStoreFile("user_preferences.pb") }
            )
        }

        @Provides
        @Singleton
        fun provideRoutesDataStore(@ApplicationContext context: Context): DataStore<SavedRoutesProto> {
            return DataStoreFactory.create(
                serializer = SavedRouteSerializer,
                produceFile = { context.dataStoreFile("saved_routes.pb") }
            )
        }
    }
}


