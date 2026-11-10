package com.upn.nutriupn.presentation.screens.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PerfilScreen(
    onEditarPerfil: () -> Unit,
    onIrRecordatorios: () -> Unit,
    onIrGuias: () -> Unit,
    onSesionCerrada: () -> Unit,
    viewModel: PerfilViewModel = viewModel()
) {
    val state = viewModel.state
    val usuario = state.usuario

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Mi Perfil", style = MaterialTheme.typography.headlineMedium)

            if (usuario != null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "Nombre: ${usuario.nombre}", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Correo: ${usuario.correo}")
                        Text(text = "Peso: ${usuario.peso} kg")
                        Text(text = "Altura: ${usuario.altura} cm")
                        Text(text = "Edad: ${usuario.edad} años")
                        Text(text = "Nivel de actividad: ${usuario.nivelActividad}")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "💧 Meta de Agua: ${usuario.metaAguaMl} ml")
                        Text(text = "🔥 Meta de Calorías: ${usuario.metaKcal} kcal")
                    }
                }
            }

            Button(onClick = onEditarPerfil, modifier = Modifier.fillMaxWidth()) {
                Text("Editar perfil")
            }

            OutlinedButton(onClick = onIrRecordatorios, modifier = Modifier.fillMaxWidth()) {
                Text("Recordatorios")
            }

            OutlinedButton(onClick = onIrGuias, modifier = Modifier.fillMaxWidth()) {
                Text("Guías")
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.cerrarSesion(onSesionCerrada)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}