package com.upn.nutriupn.presentation.screens.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Pantalla en blanco. Responsable: Jair.
 * Crea en esta carpeta tu ViewModel y tu State, y lo que necesites en data y domain.
 * El boton es temporal, para poder seguir navegando la app. Reemplazalo con la pantalla real.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun PerfilScreen(
    onEditarPerfil: () -> Unit,
    onIrRecordatorios: () -> Unit,
    onIrGuias: () -> Unit,
    onSesionCerrada: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        TextButton(onClick = onIrRecordatorios, modifier = Modifier.align(Alignment.Center)) {
            Text("Ir a Recordatorios (temporal)")
        }
    }
}
