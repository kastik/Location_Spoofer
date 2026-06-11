package com.kastik.locationspoofer.spoofer.di

import com.kastik.locationspoofer.spoofer.SpoofDataSource
import com.kastik.locationspoofer.spoofer.SpoofDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SpoofModule{

    @Binds
    internal abstract fun bindSpoofDataSource(impl: SpoofDataSourceImpl): SpoofDataSource

}