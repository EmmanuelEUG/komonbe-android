package com.emma.proyects.komonbe.core.hardware.qrscanner.di

import android.content.Context
import android.content.pm.PackageManager
import com.emma.proyects.komonbe.core.hardware.qrscanner.data.QrScannerRepositoryImpl
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.QrScannerRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class QrScannerModule {

    @Binds
    @Singleton
    abstract fun bindQrScannerRepository(impl: QrScannerRepositoryImpl): QrScannerRepository

    companion object {
        @Provides
        @Singleton
        fun providePackageManager(
            @ApplicationContext context: Context,
        ): PackageManager = context.packageManager
    }
}
