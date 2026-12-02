package com.emma.proyects.komonbe.features.auth.di

import com.emma.proyects.komonbe.core.di.KomonBeRetrofit
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.api.AuthApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthNetworkModule {

    @Provides
    @Singleton
    fun provideAuthApi(@KomonBeRetrofit retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)
}
