package com.upn.nutriupn

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.upn.nutriupn.presentation.common.AppScaffold
import com.upn.nutriupn.presentation.navigation.AppNavigation
import com.upn.nutriupn.ui.theme.NutriUPNTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tema solo claro: los iconos de las barras del sistema siempre van oscuros
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val contenedor = AppContainer(this)
        setContent {
            NutriUPNTheme {
                val navHostController = rememberNavController()
                AppScaffold(navHostController) { paddingValues ->
                    AppNavigation(
                        navHostController = navHostController,
                        contenedor = contenedor,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = paddingValues.calculateBottomPadding())
                            .consumeWindowInsets(PaddingValues(bottom = paddingValues.calculateBottomPadding()))
                            .imePadding()
                    )
                }
            }
        }
    }
}
