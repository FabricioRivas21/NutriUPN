package com.upn.nutriupn.presentation.screens.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Pantalla en blanco. Responsable: Integrante 1.
 * Crea en esta carpeta tu ViewModel y tu State, y lo que necesites en data y domain.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun InicioScreen(
    onIrComidas: () -> Unit,
    onIrPerfil: () -> Unit,
    onIrRecordatorios: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface))
}
