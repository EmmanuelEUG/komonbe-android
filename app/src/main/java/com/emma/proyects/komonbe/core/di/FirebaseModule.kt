package com.emma.proyects.komonbe.core.di

import com.emma.proyects.komonbe.core.firebase.FirebaseLiveGpsRepository
import com.emma.proyects.komonbe.core.firebase.FirebasePushManager
import com.emma.proyects.komonbe.features.notifications.domain.repositories.PushRepository
import com.emma.proyects.komonbe.features.routes.domain.repositories.RealtimeGpsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FirebaseModule {

    @Binds
    @Singleton
    abstract fun bindRealtimeGpsRepository(
        impl: FirebaseLiveGpsRepository,
    ): RealtimeGpsRepository

    @Binds
    @Singleton
    abstract fun bindPushRepository(
        impl: FirebasePushManager,
    ): PushRepository
}
