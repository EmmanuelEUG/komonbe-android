package com.emma.proyects.komonbe.core.di

import android.content.Context
import androidx.room.Room
import com.emma.proyects.komonbe.core.database.KomonBeDatabase
import com.emma.proyects.komonbe.core.database.dao.BookingDao
import com.emma.proyects.komonbe.core.database.dao.RouteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideKomonBeDatabase(
        @ApplicationContext context: Context,
    ): KomonBeDatabase = Room.databaseBuilder(
        context,
        KomonBeDatabase::class.java,
        "komonbe_offline.db",
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    @Provides
    fun provideBookingDao(database: KomonBeDatabase): BookingDao = database.bookingDao()

    @Provides
    fun provideRouteDao(database: KomonBeDatabase): RouteDao = database.routeDao()
}
