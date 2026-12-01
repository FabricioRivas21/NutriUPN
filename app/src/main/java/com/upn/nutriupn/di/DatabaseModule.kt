package com.upn.nutriupn.di

import android.content.Context
import com.upn.nutriupn.data.local.AppDatabase
import com.upn.nutriupn.data.repository.ComidaRepositoryImpl
import com.upn.nutriupn.data.repository.UsuarioRepositoryImpl
import com.upn.nutriupn.domain.repository.ComidaRepository
import com.upn.nutriupn.domain.repository.UsuarioRepository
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getDatabase(context)

    @Provides
    @Singleton
    fun provideUsuarioRepository(database: AppDatabase): UsuarioRepository =
        UsuarioRepositoryImpl(database.usuarioDao())

    @Provides
    @Singleton
    fun provideComidaRepository(database: AppDatabase): ComidaRepository =
        ComidaRepositoryImpl(database.comidaDao())
}
