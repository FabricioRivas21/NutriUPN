package com.upn.nutriupn

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upn.nutriupn.data.local.AppDatabase
import com.upn.nutriupn.data.repository.UsuarioRepositoryImpl
import com.upn.nutriupn.domain.usecase.IniciarSesionUseCase
import com.upn.nutriupn.domain.usecase.RegistrarUsuarioUseCase
import com.upn.nutriupn.presentation.screens.login.LoginViewModel

/** Inyeccion manual: arma base de datos, repositorios y casos de uso, como en MainActivity del ejemplo sqlite. */
class AppContainer(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val usuarioRepository = UsuarioRepositoryImpl(database.usuarioDao())

    val loginFactory = viewModelFactory {
        initializer {
            LoginViewModel(IniciarSesionUseCase(usuarioRepository), RegistrarUsuarioUseCase(usuarioRepository))
        }
    }
}
