package com.upn.nutriupn.di

import com.upn.nutriupn.data.remote.api.ComidaApiService
import com.upn.nutriupn.data.repository.ComidaRemotaRepositoryImpl
import com.upn.nutriupn.domain.repository.ComidaRemotaRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // URL que muestra desplegar.sh al final (debe terminar en /)
    private const val BASE_URL = "https://i2esp1c9h4.execute-api.us-east-1.amazonaws.com/dev/"

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        val cliente = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideComidaApiService(retrofit: Retrofit): ComidaApiService =
        retrofit.create(ComidaApiService::class.java)

    @Provides
    @Singleton
    fun provideComidaRemotaRepository(api: ComidaApiService): ComidaRemotaRepository =
        ComidaRemotaRepositoryImpl(api)
}
