package com.upn.nutriupn.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.upn.nutriupn.AppContainer
import com.upn.nutriupn.presentation.screens.comidas.ComidasScreen
import com.upn.nutriupn.presentation.screens.comidas.ComidasViewModel
import com.upn.nutriupn.presentation.screens.guias.GuiasScreen
import com.upn.nutriupn.presentation.screens.guias.GuiasViewModel
import com.upn.nutriupn.presentation.screens.inicio.InicioScreen
import com.upn.nutriupn.presentation.screens.inicio.InicioViewModel
import com.upn.nutriupn.presentation.screens.login.LoginScreen
import com.upn.nutriupn.presentation.screens.login.LoginViewModel
import com.upn.nutriupn.presentation.screens.onboarding.OnboardingScreen
import com.upn.nutriupn.presentation.screens.onboarding.OnboardingViewModel
import com.upn.nutriupn.presentation.screens.perfil.PerfilScreen
import com.upn.nutriupn.presentation.screens.perfil.PerfilViewModel
import com.upn.nutriupn.presentation.screens.recordatorios.RecordatoriosScreen
import com.upn.nutriupn.presentation.screens.recordatorios.RecordatoriosViewModel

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
            val usuario by contenedor.usuarioRepository.getUsuarioActivo().collectAsState(initial = null)
            val usuarioId = usuario?.id
            if (usuarioId != null) {
                val viewModel: OnboardingViewModel = viewModel(
                    key = "onboarding-$usuarioId",
                    factory = OnboardingViewModel.Factory(
                        actualizarPerfilUseCase = contenedor.actualizarPerfilUseCase,
                        usuarioId = usuarioId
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
                    viewModel = viewModel
                )
            }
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
            val viewModel: ComidasViewModel = hiltViewModel()
            ComidasScreen(
                viewModel = viewModel,
                onIrPerfil = { navHostController.navegarTab(RutasNav.PERFIL) },
                onIrRecordatorios = { navHostController.navigate(RutasNav.RECORDATORIOS) }
            )
        }
        composable(RutasNav.GUIAS) {
            val viewModel: GuiasViewModel = viewModel(factory = contenedor.guiasFactory)
            GuiasScreen(
                viewModel = viewModel,
                onIrPerfil = { navHostController.navegarTab(RutasNav.PERFIL) },
                onIrRecordatorios = { navHostController.navigate(RutasNav.RECORDATORIOS) }
            )
        }
        composable(RutasNav.PERFIL) {
            val viewModel: PerfilViewModel = viewModel(
                factory = PerfilViewModel.Factory(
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
                viewModel = viewModel
            )
        }
        composable(RutasNav.RECORDATORIOS) {
            val viewModel: RecordatoriosViewModel = viewModel(factory = contenedor.recordatoriosFactory)
            RecordatoriosScreen(
                viewModel = viewModel,
                onAtras = { navHostController.popBackStack() }
            )
        }
    }
}
