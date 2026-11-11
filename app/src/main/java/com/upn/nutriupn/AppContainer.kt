package com.upn.nutriupn

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upn.nutriupn.data.local.AppDatabase
import com.upn.nutriupn.data.repository.ComidaRepositoryImpl
import com.upn.nutriupn.data.repository.FavoritoRepositoryImpl
import com.upn.nutriupn.data.repository.HidratacionRepositoryImpl
import com.upn.nutriupn.data.repository.UsuarioRepositoryImpl
import com.upn.nutriupn.domain.usecase.ActualizarPerfilUseCase
import com.upn.nutriupn.domain.usecase.AlternarFavoritoUseCase
import com.upn.nutriupn.domain.usecase.CerrarSesionUseCase
import com.upn.nutriupn.domain.usecase.GetComidasUseCase
import com.upn.nutriupn.domain.usecase.GetFavoritosUseCase
import com.upn.nutriupn.domain.usecase.GetHidratacionUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import com.upn.nutriupn.domain.usecase.ActualizarComidaUseCase
import com.upn.nutriupn.domain.usecase.EliminarComidaUseCase
import com.upn.nutriupn.domain.usecase.IniciarSesionUseCase
import com.upn.nutriupn.domain.usecase.RegistrarComidaUseCase
import com.upn.nutriupn.domain.usecase.RegistrarUsuarioUseCase
import com.upn.nutriupn.domain.usecase.SumarAguaUseCase
import com.upn.nutriupn.presentation.screens.comidas.ComidasViewModel
import com.upn.nutriupn.presentation.screens.guias.GuiasViewModel
import com.upn.nutriupn.presentation.screens.inicio.InicioViewModel
import com.upn.nutriupn.presentation.screens.login.LoginViewModel
import com.upn.nutriupn.presentation.screens.onboarding.OnboardingViewModel
import com.upn.nutriupn.presentation.screens.perfil.PerfilViewModel
import com.upn.nutriupn.presentation.screens.recordatorios.RecordatoriosViewModel

/** Inyeccion manual: arma base de datos, repositorios y casos de uso, como en MainActivity del ejemplo sqlite. */
class AppContainer(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val usuarioRepository = UsuarioRepositoryImpl(database.usuarioDao())
    private val comidaRepository = ComidaRepositoryImpl(database.comidaDao())
    private val hidratacionRepository = HidratacionRepositoryImpl(database.hidratacionDao())
    private val favoritoRepository = FavoritoRepositoryImpl(database.favoritoDao())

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
    val onboardingFactory = viewModelFactory {
        initializer {
            OnboardingViewModel(
                GetUsuarioActivoUseCase(usuarioRepository),
                ActualizarPerfilUseCase(usuarioRepository)
            )
        }
    }
    val perfilFactory = viewModelFactory {
        initializer {
            PerfilViewModel(
                GetUsuarioActivoUseCase(usuarioRepository),
                CerrarSesionUseCase(usuarioRepository)
            )
        }
    }
    val guiasFactory = viewModelFactory {
        initializer {
            GuiasViewModel(
                GetUsuarioActivoUseCase(usuarioRepository),
                GetFavoritosUseCase(favoritoRepository),
                AlternarFavoritoUseCase(favoritoRepository)
            )
        }
    }
    val recordatoriosFactory = viewModelFactory {
        initializer {
            RecordatoriosViewModel(
                GetUsuarioActivoUseCase(usuarioRepository),
                GetHidratacionUseCase(hidratacionRepository),
                SumarAguaUseCase(hidratacionRepository)
            )
        }
    }
}
