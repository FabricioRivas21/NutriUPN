package com.upn.nutriupn

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upn.nutriupn.data.local.AppDatabase
import com.upn.nutriupn.data.repository.ComidaRepositoryImpl
import com.upn.nutriupn.data.repository.HidratacionRepositoryImpl
import com.upn.nutriupn.data.repository.UsuarioRepositoryImpl
import com.upn.nutriupn.domain.usecase.GetComidasUseCase
import com.upn.nutriupn.domain.usecase.GetHidratacionUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import com.upn.nutriupn.domain.usecase.ActualizarComidaUseCase
import com.upn.nutriupn.domain.usecase.EliminarComidaUseCase
import com.upn.nutriupn.domain.usecase.IniciarSesionUseCase
import com.upn.nutriupn.domain.usecase.RegistrarComidaUseCase
import com.upn.nutriupn.domain.usecase.RegistrarUsuarioUseCase
import com.upn.nutriupn.domain.usecase.SumarAguaUseCase
import com.upn.nutriupn.presentation.screens.comidas.ComidasViewModel
import com.upn.nutriupn.presentation.screens.inicio.InicioViewModel
import com.upn.nutriupn.presentation.screens.login.LoginViewModel

/** Inyeccion manual: arma base de datos, repositorios y casos de uso, como en MainActivity del ejemplo sqlite. */
class AppContainer(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val usuarioRepository = UsuarioRepositoryImpl(database.usuarioDao())
    private val comidaRepository = ComidaRepositoryImpl(database.comidaDao())
    private val hidratacionRepository = HidratacionRepositoryImpl(database.hidratacionDao())

    val loginFactory = viewModelFactory {
        initializer {
            LoginViewModel(IniciarSesionUseCase(usuarioRepository), RegistrarUsuarioUseCase(usuarioRepository))
        }
    }
    val comidasFactory = viewModelFactory {
        initializer {
            ComidasViewModel(
                GetUsuarioActivoUseCase(usuarioRepository),
                GetComidasUseCase(comidaRepository),
                RegistrarComidaUseCase(comidaRepository),
                ActualizarComidaUseCase(comidaRepository),
                EliminarComidaUseCase(comidaRepository)
            )
        }
    }
    val inicioFactory = viewModelFactory {
        initializer {
            InicioViewModel(
                GetUsuarioActivoUseCase(usuarioRepository),
                GetComidasUseCase(comidaRepository),
                GetHidratacionUseCase(hidratacionRepository),
                SumarAguaUseCase(hidratacionRepository)
            )
        }
    }
}


