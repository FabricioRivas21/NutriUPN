package com.upn.nutriupn.presentation.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.upn.nutriupn.presentation.common.CampoNutri
import com.upn.nutriupn.presentation.common.Formatos
import com.upn.nutriupn.presentation.common.IconoCaja
import com.upn.nutriupn.presentation.common.NutriCard
import com.upn.nutriupn.presentation.common.NutriTopBar
import com.upn.nutriupn.presentation.common.Pildora
import com.upn.nutriupn.ui.theme.AguaFixed
import com.upn.nutriupn.ui.theme.AguaOnFixed
import com.upn.nutriupn.ui.theme.AguaPrimaria
import com.upn.nutriupn.ui.theme.Espacio
import com.upn.nutriupn.ui.theme.UpnBlack
import com.upn.nutriupn.ui.theme.UpnGold
import com.upn.nutriupn.ui.theme.UpnGoldText

private data class OpcionActividad(val nombre: String, val descripcion: String, val icono: ImageVector)

private val opcionesActividad = listOf(
    OpcionActividad("Sedentario", "Estudio o clases virtuales todo el día", Icons.Filled.Weekend),
    OpcionActividad("Ligero", "Caminatas habituales en campus y transporte", Icons.Filled.Hiking),
    OpcionActividad("Moderado", "Deporte o gimnasio 2-3 días por semana", Icons.Filled.FitnessCenter),
    OpcionActividad("Activo", "Entrenamiento intenso o equipo deportivo", Icons.Filled.SportsSoccer)
)

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    desdePerfil: Boolean,
    onAtras: () -> Unit,
    onContinuar: () -> Unit
) {
    val state by viewModel.estados.collectAsState()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        NutriTopBar(
            titulo = if (desdePerfil) "Editar perfil" else "Configura tu perfil",
            supertitulo = "NutriUPN",
            onAtras = if (desdePerfil) onAtras else null
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Espacio.margen, vertical = Espacio.md),
            verticalArrangement = Arrangement.spacedBy(Espacio.md)
        ) {
            if (!desdePerfil) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("PASO 2 DE 2", style = MaterialTheme.typography.labelSmall, color = UpnGoldText)
                    Text("100% completado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LinearProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(MaterialTheme.shapes.small),
                    color = UpnGold,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            }

            Text(
                text = if (state.nombre.isNotBlank()) "¡Personalicemos tu plan, ${state.nombre}!" else "¡Personalicemos tu plan!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "Ingresa tus datos básicos para adaptar tus metas a tu ritmo de estudio y exámenes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Metricas corporales
            NutriCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Straighten, null, tint = UpnGoldText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(Espacio.sm))
                        Text("MÉTRICAS CORPORALES", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text("Peso actual", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    CampoNutri(
                        valor = state.peso,
                        onCambio = viewModel::onPesoChanged,
                        placeholder = "Ej. 68",
                        sufijo = "kg",
                        teclado = KeyboardType.Decimal
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                        Column(Modifier.weight(1f)) {
                            Text("Altura", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(Espacio.xs))
                            CampoNutri(
                                valor = state.altura,
                                onCambio = viewModel::onAlturaChanged,
                                placeholder = "172",
                                sufijo = "cm",
                                teclado = KeyboardType.Decimal
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Edad", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(Espacio.xs))
                            CampoNutri(
                                valor = state.edad,
                                onCambio = viewModel::onEdadChanged,
                                placeholder = "21",
                                sufijo = "años",
                                teclado = KeyboardType.Number
                            )
                        }
                    }
                }
            }

            // Ritmo en el campus (nivel de actividad)
            NutriCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "RITMO EN EL CAMPUS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text("Selecciona 1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    opcionesActividad.forEach { opcion ->
                        OpcionActividadItem(
                            opcion = opcion,
                            seleccionada = state.nivelActividad == opcion.nombre,
                            onClick = { viewModel.onNivelActividadChanged(opcion.nombre) }
                        )
                    }
                }
            }

            // Plan personalizado (se recalcula en tiempo real)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, null, tint = UpnGoldText, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(Espacio.sm))
                Text("Tu plan personalizado", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            NutriCard(Modifier.fillMaxWidth(), color = AguaFixed, borde = AguaFixed) {
                Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCaja(Icons.Filled.WaterDrop, fondo = AguaPrimaria, tinte = AguaFixed, tamano = 32.dp, tamanoIcono = 18.dp)
                        Spacer(Modifier.width(Espacio.sm))
                        Text("HIDRATACIÓN", style = MaterialTheme.typography.labelMedium, color = AguaPrimaria, modifier = Modifier.weight(1f))
                        Pildora("ODS 3 Salud", fondo = MaterialTheme.colorScheme.surfaceContainerLowest, color = AguaPrimaria)
                    }
                    Text(
                        "Tu meta de agua diaria: ${Formatos.litros(state.metaAguaMl)} L",
                        style = MaterialTheme.typography.headlineSmall,
                        color = AguaOnFixed
                    )
                    Text(
                        "Aprox. ${state.metaAguaMl / 250} vasos al día durante tus clases y descansos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AguaOnFixed
                    )
                }
            }
            NutriCard(Modifier.fillMaxWidth(), color = UpnGold, borde = UpnGold) {
                Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCaja(Icons.Filled.LocalFireDepartment, fondo = UpnBlack, tinte = UpnGold, tamano = 32.dp, tamanoIcono = 18.dp)
                        Spacer(Modifier.width(Espacio.sm))
                        Text("ENERGÍA COGNITIVA", style = MaterialTheme.typography.labelMedium, color = UpnBlack)
                    }
                    Text(
                        "Calorías sugeridas: ${Formatos.miles(state.metaKcal)} kcal",
                        style = MaterialTheme.typography.headlineSmall,
                        color = UpnBlack
                    )
                    Text(
                        "Ideal para mantener tu energía y concentración en evaluaciones y trabajos en equipo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = UpnBlack
                    )
                }
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = { viewModel.guardarPerfil(onContinuar) },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UpnBlack, contentColor = UpnGold)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = UpnGold, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text(
                        if (desdePerfil) "Guardar cambios" else "Calcular y continuar",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(Modifier.height(Espacio.md))
        }
    }
}

@Composable
private fun OpcionActividadItem(opcion: OpcionActividad, seleccionada: Boolean, onClick: () -> Unit) {
    val forma = MaterialTheme.shapes.medium
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(if (seleccionada) UpnGold else MaterialTheme.colorScheme.surfaceContainerLow)
            .then(if (seleccionada) Modifier.border(1.dp, UpnGoldText, forma) else Modifier)
            .clickable(onClick = onClick)
            .padding(Espacio.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoCaja(
            opcion.icono,
            fondo = if (seleccionada) UpnBlack else MaterialTheme.colorScheme.surfaceContainerLowest,
            tinte = if (seleccionada) UpnGold else MaterialTheme.colorScheme.onSurfaceVariant,
            tamano = 36.dp,
            tamanoIcono = 18.dp
        )
        Spacer(Modifier.width(Espacio.sm))
        Column(Modifier.weight(1f)) {
            Text(
                if (opcion.nombre == "Moderado") "Moderado (Recomendado)" else opcion.nombre,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (seleccionada) UpnBlack else MaterialTheme.colorScheme.onSurface
            )
            Text(
                opcion.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = if (seleccionada) UpnBlack else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (seleccionada) {
            Icon(Icons.Filled.CheckCircle, "Seleccionado", tint = UpnBlack, modifier = Modifier.size(20.dp))
        }
    }
}
