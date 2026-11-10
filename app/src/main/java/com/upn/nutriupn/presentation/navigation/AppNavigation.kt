package com.upn.nutriupn.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.upn.nutriupn.AppContainer
import com.upn.nutriupn.presentation.screens.comidas.ComidasScreen
import com.upn.nutriupn.presentation.screens.guias.GuiasScreen
import com.upn.nutriupn.presentation.screens.inicio.InicioScreen
import com.upn.nutriupn.presentation.screens.inicio.InicioViewModel
import com.upn.nutriupn.presentation.screens.login.LoginScreen
import com.upn.nutriupn.presentation.screens.login.LoginViewModel
import com.upn.nutriupn.presentation.screens.onboarding.OnboardingScreen
import com.upn.nutriupn.presentation.screens.perfil.PerfilScreen
import com.upn.nutriupn.presentation.screens.recordatorios.RecordatoriosScreen

/** Cambia de pestana conservando el estado; Inicio es siempre la raiz despues de iniciar sesion. */
fun NavHostController.navegarTab(ruta: String) {
    navigate(ruta) {
        popUpTo(RutasNav.INICIO) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavigation(
    navHostController: NavHostController,
    contenedor: AppContainer,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navHostController,
        startDestination = RutasNav.LOGIN,
        modifier = modifier
    ) {
        composable(RutasNav.LOGIN) {
            val viewModel: LoginViewModel = viewModel(factory = contenedor.loginFactory)
            LoginScreen(
                viewModel = viewModel,
                onSesionIniciada = { navHostController.navigate(RutasNav.onboarding()) }
            )
        }
        composable(
            route = RutasNav.ONBOARDING,
            arguments = listOf(navArgument("desdePerfil") {
                type = NavType.BoolType
                defaultValue = false
            })
        ) { entrada ->
            val desdePerfil = entrada.arguments?.getBoolean("desdePerfil") ?: false
            // Instanciamos el ViewModel usando la factoría del contenedor
            val viewModel: com.upn.nutriupn.presentation.screens.onboarding.OnboardingViewModel = viewModel(
                factory = com.upn.nutriupn.presentation.screens.onboarding.OnboardingViewModel.Factory(
                    actualizarPerfilUseCase = contenedor.actualizarPerfilUseCase,
                    usuarioId = 1 // ID por defecto del usuario activo actual
                )
            )
            OnboardingScreen(
                desdePerfil = desdePerfil,
                onAtras = { navHostController.popBackStack() },
                onContinuar = {
                    if (desdePerfil) {
                        navHostController.popBackStack()
                    } else {
                        navHostController.navigate(RutasNav.INICIO) {
                            popUpTo(RutasNav.LOGIN) { inclusive = true }
                        }
                    }
                },
                viewModel = viewModel // Pasamos el ViewModel con su factoría
            )
        }
        composable(RutasNav.INICIO) {
            val viewModel: InicioViewModel = viewModel(factory = contenedor.inicioFactory)
            InicioScreen(
                viewModel = viewModel,
                onIrComidas = { navHostController.navegarTab(RutasNav.COMIDAS) },
                onIrPerfil = { navHostController.navegarTab(RutasNav.PERFIL) },
                onIrRecordatorios = { navHostController.navigate(RutasNav.RECORDATORIOS) }
            )
        }
        composable(RutasNav.COMIDAS) {
            ComidasScreen(
                onIrPerfil = { navHostController.navegarTab(RutasNav.PERFIL) },
                onIrRecordatorios = { navHostController.navigate(RutasNav.RECORDATORIOS) }
            )
        }
        composable(RutasNav.GUIAS) {
            GuiasScreen(
                onIrPerfil = { navHostController.navegarTab(RutasNav.PERFIL) },
                onIrRecordatorios = { navHostController.navigate(RutasNav.RECORDATORIOS) }
            )
        }
        composable(RutasNav.PERFIL) {
            // Instanciamos el PerfilViewModel usando la factoría del contenedor
            val viewModel: com.upn.nutriupn.presentation.screens.perfil.PerfilViewModel = viewModel(
                factory = com.upn.nutriupn.presentation.screens.perfil.PerfilViewModel.Factory(
                    usuarioRepository = contenedor.usuarioRepository,
                    cerrarSesionUseCase = contenedor.cerrarSesionUseCase
                )
            )
            PerfilScreen(
                onEditarPerfil = { navHostController.navigate(RutasNav.onboarding(desdePerfil = true)) },
                onIrRecordatorios = { navHostController.navigate(RutasNav.RECORDATORIOS) },
                onIrGuias = { navHostController.navegarTab(RutasNav.GUIAS) },
                onSesionCerrada = {
                    navHostController.navigate(RutasNav.LOGIN) {
                        popUpTo(navHostController.graph.id) { inclusive = true }
                    }
                },
                viewModel = viewModel // Pasamos el ViewModel con su factoría
            )
        }
        composable(RutasNav.RECORDATORIOS) {
            RecordatoriosScreen(onAtras = { navHostController.popBackStack() })
        }
    }
}
