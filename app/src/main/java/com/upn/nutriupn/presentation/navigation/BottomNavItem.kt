package com.upn.nutriupn.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector,
    val iconoActivo: ImageVector
) {
    object Inicio : BottomNavItem(RutasNav.INICIO, "Inicio", Icons.Outlined.Home, Icons.Filled.Home)
    object Comidas : BottomNavItem(RutasNav.COMIDAS, "Comidas", Icons.Outlined.Restaurant, Icons.Filled.Restaurant)
    object Guias : BottomNavItem(RutasNav.GUIAS, "Guías", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Filled.MenuBook)
    object Perfil : BottomNavItem(RutasNav.PERFIL, "Perfil", Icons.Outlined.Person, Icons.Filled.Person)
}
