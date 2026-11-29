package com.upn.nutriupn.presentation.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun OnboardingScreen(
    desdePerfil: Boolean,
    onAtras: () -> Unit,
    onContinuar: () -> Unit,
    viewModel: OnboardingViewModel = viewModel()
) {
    val state = viewModel.state
    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (desdePerfil) "Editar Perfil Nutricional" else "Configura tu Perfil",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = state.peso,
                onValueChange = { viewModel.onPesoChanged(it) },
                label = { Text("Peso (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.altura,
                onValueChange = { viewModel.onAlturaChanged(it) },
                label = { Text("Altura (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.edad,
                onValueChange = { viewModel.onEdadChanged(it) },
                label = { Text("Edad") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Tarjeta informativa con las metas calculadas en tiempo real (con tu fórmula)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Tus Metas Estimadas:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "💧 Meta de Agua: ${state.metaAguaMl} ml")
                    Text(text = "🔥 Meta Calorías: ${state.metaKcal} kcal")
                }
            }

            if (state.error != null) {
                Text(text = state.error!!, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    viewModel.guardarPerfil(onContinuar)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (desdePerfil) "Guardar Cambios" else "Calcular y Continuar")
            }

            if (desdePerfil) {
                OutlinedButton(
                    onClick = onAtras,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar")
                }
            }
        }
    }
}