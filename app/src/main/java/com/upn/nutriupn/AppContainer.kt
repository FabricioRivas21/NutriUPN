package com.upn.nutriupn

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upn.nutriupn.data.local.AppDatabase
import com.upn.nutriupn.data.repository.ComidaRepositoryImpl
import com.upn.nutriupn.data.repository.HidratacionRepositoryImpl
import com.upn.nutriupn.data.repository.UsuarioRepositoryImpl
import com.upn.nutriupn.domain.usecase.ActualizarPerfilUseCase
import com.upn.nutriupn.domain.usecase.CerrarSesionUseCase
import com.upn.nutriupn.domain.usecase.GetComidasUseCase
import com.upn.nutriupn.domain.usecase.GetHidratacionUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import com.upn.nutriupn.domain.usecase.IniciarSesionUseCase
import com.upn.nutriupn.domain.usecase.RegistrarUsuarioUseCase
import com.upn.nutriupn.domain.usecase.SumarAguaUseCase
import com.upn.nutriupn.presentation.screens.inicio.InicioViewModel
import com.upn.nutriupn.presentation.screens.login.LoginViewModel

class AppContainer(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    val usuarioRepository = UsuarioRepositoryImpl(database.usuarioDao())
    private val comidaRepository = ComidaRepositoryImpl(database.comidaDao())
    private val hidratacionRepository = HidratacionRepositoryImpl(database.hidratacionDao())

    // NUEVOS CASOS DE USO DECLARADOS COMO PROPIEDADES EN MINÚSCULA:
    val actualizarPerfilUseCase = ActualizarPerfilUseCase(usuarioRepository)
    val cerrarSesionUseCase = CerrarSesionUseCase(usuarioRepository)

    val loginFactory = viewModelFactory {
        initializer {
            LoginViewModel(IniciarSesionUseCase(usuarioRepository), RegistrarUsuarioUseCase(usuarioRepository))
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