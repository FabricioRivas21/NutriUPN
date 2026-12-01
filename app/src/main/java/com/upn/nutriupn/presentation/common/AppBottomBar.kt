package com.upn.nutriupn.presentation.common

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.upn.nutriupn.presentation.navigation.BottomNavItem
import com.upn.nutriupn.presentation.navigation.navegarTab
import com.upn.nutriupn.ui.theme.UpnBlack
import com.upn.nutriupn.ui.theme.UpnGold

@Composable
fun AppBottomBar(navHostController: NavHostController) {
    val opciones = listOf(BottomNavItem.Inicio, BottomNavItem.Comidas, BottomNavItem.Guias, BottomNavItem.Perfil)

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        val navBackStackEntry by navHostController.currentBackStackEntryAsState()
        val rutaActual = navBackStackEntry?.destination?.route

        opciones.forEach { item ->
            val seleccionado = rutaActual == item.ruta
            NavigationBarItem(
                icon = { Icon(if (seleccionado) item.iconoActivo else item.icono, item.titulo) },
                label = {
                    Text(
                        item.titulo,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (seleccionado) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                },
                selected = seleccionado,
                onClick = { navHostController.navegarTab(item.ruta) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = UpnGold,
                    selectedIconColor = UpnBlack,
                    selectedTextColor = UpnBlack,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
