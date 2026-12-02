package com.emma.proyects.komonbe.features.routes.di

import com.emma.proyects.komonbe.features.routes.data.repositories.RoutesRepositoryImpl
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RoutesRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRoutesRepository(
        routesRepositoryImpl: RoutesRepositoryImpl,
    ): RoutesRepository
}
