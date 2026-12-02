package com.emma.proyects.komonbe.features.routes.di

import com.emma.proyects.komonbe.core.di.KomonBeRetrofit
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.api.RoutesApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RoutesNetworkModule {

    @Provides
    @Singleton
    fun provideRoutesApi(@KomonBeRetrofit retrofit: Retrofit): RoutesApi =
        retrofit.create(RoutesApi::class.java)
}
