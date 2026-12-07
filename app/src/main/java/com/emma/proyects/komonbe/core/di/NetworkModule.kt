package com.emma.proyects.komonbe.core.di

import com.emma.proyects.komonbe.BuildConfig
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.core.network.AuthInterceptor
import com.emma.proyects.komonbe.core.network.BaseUrlResolver
import com.emma.proyects.komonbe.core.network.DefaultSessionExpiryHandler
import com.emma.proyects.komonbe.core.network.SessionExpiryHandler
import com.emma.proyects.komonbe.core.network.TokenProvider
import com.emma.proyects.komonbe.features.auth.data.datasources.local.SessionLocalDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @ApiBaseUrl
    fun provideBaseUrl(): String = BaseUrlResolver.resolve(BuildConfig.BASE_URL)

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideApiErrorParser(json: Json): ApiErrorParser = ApiErrorParser(json)

    @Provides
    @Singleton
    fun provideTokenProvider(localDataSource: SessionLocalDataSource): TokenProvider = localDataSource

    @Provides
    @Singleton
    fun provideSessionExpiryHandler(impl: DefaultSessionExpiryHandler): SessionExpiryHandler = impl

    @Provides
    @Singleton
    fun provideAuthInterceptor(
        tokenProvider: TokenProvider,
        sessionExpiryHandler: SessionExpiryHandler,
    ): AuthInterceptor = AuthInterceptor(tokenProvider, sessionExpiryHandler)

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    @Provides
    @Singleton
    @KomonBeRetrofit
    fun provideKomonBeRetrofit(
        @ApiBaseUrl baseUrl: String,
        okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
}
