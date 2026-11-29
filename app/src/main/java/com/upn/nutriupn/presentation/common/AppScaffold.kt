package com.upn.nutriupn.presentation.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.upn.nutriupn.presentation.navigation.RutasNav

@Composable
fun AppScaffold(navHostController: NavHostController, content: @Composable (PaddingValues) -> Unit) {
    val entrada by navHostController.currentBackStackEntryAsState()
    val mostrarBarra = RutasNav.tieneBarraInferior(entrada?.destination?.route)
    Scaffold(
        bottomBar = { if (mostrarBarra) AppBottomBar(navHostController) }
    ) { paddingValues ->
        content(paddingValues)
    }
}
