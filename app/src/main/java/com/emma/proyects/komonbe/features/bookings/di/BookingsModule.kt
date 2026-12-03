package com.emma.proyects.komonbe.features.bookings.di

import com.emma.proyects.komonbe.core.di.KomonBeRetrofit
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.api.BookingsApi
import com.emma.proyects.komonbe.features.bookings.data.repositories.BookingsRepositoryImpl
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BookingsNetworkModule {

    @Provides
    @Singleton
    fun provideBookingsApi(@KomonBeRetrofit retrofit: Retrofit): BookingsApi =
        retrofit.create(BookingsApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BookingsRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBookingsRepository(
        impl: BookingsRepositoryImpl,
    ): BookingsRepository
}
