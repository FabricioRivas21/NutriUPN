package com.upn.nutriupn.presentation.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.upn.nutriupn.domain.model.NivelActividad
import com.upn.nutriupn.presentation.common.AvatarUsuario
import com.upn.nutriupn.presentation.common.CampoNutri
import com.upn.nutriupn.presentation.common.Formatos
import com.upn.nutriupn.presentation.common.IconoCaja
import com.upn.nutriupn.presentation.common.NutriCard
import com.upn.nutriupn.presentation.common.NutriTopBar
import com.upn.nutriupn.presentation.common.Pildora
import com.upn.nutriupn.presentation.event.OnboardingEvent
import com.upn.nutriupn.ui.theme.AguaFixed
import com.upn.nutriupn.ui.theme.AguaOnFixed
import com.upn.nutriupn.ui.theme.AguaOnFixedVariant
import com.upn.nutriupn.ui.theme.AguaPrimaria
import com.upn.nutriupn.ui.theme.Espacio
import com.upn.nutriupn.ui.theme.Outfit
import com.upn.nutriupn.ui.theme.UpnDark
import com.upn.nutriupn.ui.theme.UpnGold
import com.upn.nutriupn.ui.theme.UpnGoldEnd
import com.upn.nutriupn.ui.theme.UpnGoldText

private val PESOS_RAPIDOS = listOf(55, 62, 68, 75, 82)

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    desdePerfil: Boolean,
    onAtras: () -> Unit,
    onContinuar: () -> Unit
) {
    val estados by viewModel.estados.collectAsState()
    val scroll = rememberScrollState()
    var posicionResultados by remember { mutableIntStateOf(0) }

    LaunchedEffect(estados.guardado) {
        if (estados.guardado) {
            viewModel.onEvento(OnboardingEvent.OnGuardadoConsumido)
            onContinuar()
        }
    }
    LaunchedEffect(estados.calculos) {
        if (estados.calculos > 0) scroll.animateScrollTo(posicionResultados)
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        NutriTopBar(
            titulo = if (desdePerfil) "Editar perfil" else "Configura tu perfil",
            supertitulo = "NutriUPN",
            onAtras = if (desdePerfil) onAtras else null,
            acciones = { AvatarUsuario(estados.avatar, onClick = {}) }
        )
        Column(Modifier.weight(1f).imePadding().verticalScroll(scroll).padding(bottom = Espacio.xl)) {
            if (!desdePerfil) Progreso(estados.calculado)
            Column(Modifier.padding(horizontal = Espacio.margen, vertical = 12.dp)) {
                Text(
                    if (desdePerfil) "Actualiza tus datos, ${estados.primerNombre}"
                    else "¡Personalicemos tu plan, ${estados.primerNombre}!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Con tu peso, estatura, edad y ritmo de actividad calculamos tus metas de agua y calorías para tus días de clase y exámenes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Espacio.xs)
                )
            }
            TarjetaEnfoque()
            Column(
                Modifier.padding(horizontal = Espacio.margen),
                verticalArrangement = Arrangement.spacedBy(Espacio.md)
            ) {
                TarjetaMetricas(estados, viewModel::onEvento)
                TarjetaRitmo(estados.nivel) { viewModel.onEvento(OnboardingEvent.OnNivelChange(it)) }
                Button(
                    onClick = { viewModel.onEvento(OnboardingEvent.OnCalcular) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, UpnGold.copy(alpha = 0.3f)),
                    colors = ButtonDefaults.buttonColors(containerColor = UpnDark, contentColor = UpnGold)
                ) {
                    Icon(Icons.Filled.SmartToy, null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(Espacio.sm))
                    Text("Calcular mis metas", style = MaterialTheme.typography.labelLarge)
                }
            }
            AnimatedVisibility(estados.calculado) {
                Resultados(
                    estados = estados,
                    desdePerfil = desdePerfil,
                    onGuardar = { viewModel.onEvento(OnboardingEvent.OnGuardar) },
                    modifier = Modifier.onGloballyPositioned { posicionResultados = it.positionInParent().y.toInt() }
                )
            }
        }
    }
}

@Composable
private fun Progreso(calculado: Boolean) {
    Column(Modifier.padding(horizontal = Espacio.margen).padding(top = Espacio.md, bottom = Espacio.sm)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "PASO ${if (calculado) 2 else 1} DE 2",
                style = MaterialTheme.typography.labelMedium,
                color = UpnGoldText,
                fontWeight = FontWeight.Bold
            )
            Text(
                if (calculado) "Plan listo" else "Tus datos",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(Espacio.sm))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.weight(1f).height(8.dp).clip(CircleShape).background(UpnGold))
            Box(
                Modifier.weight(1f).height(8.dp).clip(CircleShape)
                    .background(if (calculado) UpnGold else MaterialTheme.colorScheme.surfaceContainerHigh)
            )
        }
    }
}

@Composable
private fun TarjetaEnfoque() {
    Row(
        modifier = Modifier
            .padding(horizontal = Espacio.margen)
            .padding(bottom = Espacio.md)
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, UpnGold.copy(alpha = 0.2f), MaterialTheme.shapes.large)
            .padding(Espacio.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espacio.md)
    ) {
        IconoCaja(Icons.Filled.School, UpnGold.copy(alpha = 0.2f), UpnGoldText, 48.dp, 24.dp, CircleShape)
        Column {
            Text("Enfoque Universitario UPN", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "Alineado al ODS 3 para cuidar tu concentración y bienestar diario.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun TituloSeccion(icono: ImageVector, texto: String, extra: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
        Icon(icono, null, tint = UpnGold, modifier = Modifier.size(20.dp))
        Text(
            texto.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = UpnDark,
            modifier = Modifier.weight(1f)
        )
        if (extra != null) {
            Text(extra, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TarjetaMetricas(estados: OnboardingState, onEvento: (OnboardingEvent) -> Unit) {
    NutriCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Espacio.lg), verticalArrangement = Arrangement.spacedBy(Espacio.md)) {
            TituloSeccion(Icons.Filled.Tune, "Métricas corporales")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    EtiquetaMetrica("Peso actual")
                    if (estados.peso.isNotEmpty()) {
                        Text(
                            "${estados.peso} kg",
                            style = MaterialTheme.typography.labelMedium,
                            color = UpnGoldText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                CampoNutri(
                    valor = estados.peso,
                    onCambio = { onEvento(OnboardingEvent.OnPesoChange(it)) },
                    placeholder = "68",
                    sufijo = "kg",
                    teclado = KeyboardType.Number,
                    estilo = MaterialTheme.typography.headlineSmall,
                    error = estados.errorPeso
                )
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(top = Espacio.xs),
                    horizontalArrangement = Arrangement.spacedBy(Espacio.sm)
                ) {
                    PESOS_RAPIDOS.forEach { peso ->
                        val activo = estados.peso == peso.toString()
                        Text(
                            "$peso kg",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (activo) UpnDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (activo) UpnGold else MaterialTheme.colorScheme.surfaceContainer)
                                .clickable { onEvento(OnboardingEvent.OnPesoRapido(peso)) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.md)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EtiquetaMetrica("Estatura")
                    CampoNutri(
                        valor = estados.altura,
                        onCambio = { onEvento(OnboardingEvent.OnAlturaChange(it)) },
                        placeholder = "170",
                        sufijo = "cm",
                        teclado = KeyboardType.Number,
                        estilo = MaterialTheme.typography.headlineSmall,
                        error = estados.errorAltura
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EtiquetaMetrica("Edad")
                    CampoNutri(
                        valor = estados.edad,
                        onCambio = { onEvento(OnboardingEvent.OnEdadChange(it)) },
                        placeholder = "20",
                        sufijo = "años",
                        teclado = KeyboardType.Number,
                        estilo = MaterialTheme.typography.headlineSmall,
                        error = estados.errorEdad
                    )
                }
            }
        }
    }
}

@Composable
private fun EtiquetaMetrica(texto: String) {
    Text(texto, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private fun iconoNivel(nivel: NivelActividad): ImageVector = when (nivel) {
    NivelActividad.SEDENTARIO -> Icons.Filled.Chair
    NivelActividad.LIGERO -> Icons.Filled.Hiking
    NivelActividad.MODERADO -> Icons.Filled.FitnessCenter
    NivelActividad.ACTIVO -> Icons.Filled.SportsSoccer
}

@Composable
private fun TarjetaRitmo(seleccionado: NivelActividad, onCambio: (NivelActividad) -> Unit) {
    NutriCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Espacio.lg), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TituloSeccion(Icons.AutoMirrored.Filled.DirectionsRun, "Ritmo en el campus", "Elige 1")
            NivelActividad.entries.forEach { nivel ->
                val activo = nivel == seleccionado
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(if (activo) UpnGold else MaterialTheme.colorScheme.surfaceContainerLow)
                        .clickable { onCambio(nivel) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconoCaja(
                        iconoNivel(nivel),
                        if (activo) UpnDark else MaterialTheme.colorScheme.surfaceContainer,
                        if (activo) UpnGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (nivel == NivelActividad.MODERADO) "${nivel.titulo} (Recomendado)" else nivel.titulo,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activo) UpnDark else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.SemiBold
                        )
                        Text(
                            nivel.descripcion,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (activo) UpnDark.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (activo) {
                        Icon(Icons.Filled.CheckCircle, null, tint = UpnDark, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun Resultados(
    estados: OnboardingState,
    desdePerfil: Boolean,
    onGuardar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.padding(horizontal = Espacio.margen).padding(top = Espacio.lg),
        verticalArrangement = Arrangement.spacedBy(Espacio.md)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
            Icon(Icons.Filled.Verified, null, tint = UpnGold, modifier = Modifier.size(22.dp))
            Text(
                "Tu plan personalizado",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = UpnDark,
                modifier = Modifier.weight(1f)
            )
            Pildora("Listo", UpnDark, UpnGold)
        }
        TarjetaAgua(estados)
        TarjetaEnergia(estados)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .drawBehind { drawRect(UpnGold, size = Size(4.dp.toPx(), size.height)) }
                .padding(Espacio.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.TipsAndUpdates, null, tint = UpnGoldText, modifier = Modifier.size(24.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Consejo NutriUPN: ") }
                    append("reparte tus calorías en 3 comidas principales y 1 snack entre clases para evitar bajones de energía.")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Button(
            onClick = onGuardar,
            enabled = !estados.guardando,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = UpnGold, contentColor = UpnDark)
        ) {
            if (estados.guardando) {
                CircularProgressIndicator(Modifier.size(20.dp), color = UpnDark, strokeWidth = 2.dp)
                Spacer(Modifier.width(Espacio.sm))
                Text("Guardando...", style = MaterialTheme.typography.labelLarge)
            } else if (desdePerfil) {
                Icon(Icons.Filled.Save, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Espacio.sm))
                Text("Guardar cambios", style = MaterialTheme.typography.labelLarge)
            } else {
                Text("Continuar a mi panel principal", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(Espacio.sm))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun TarjetaAgua(estados: OnboardingState) {
    Box(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(AguaFixed)) {
        Canvas(Modifier.align(Alignment.BottomEnd).offset(24.dp, 24.dp).size(128.dp)) {
            val u = size.width / 100f
            val ola = Path().apply {
                moveTo(0f, 50 * u)
                quadraticTo(25 * u, 20 * u, 50 * u, 50 * u)
                quadraticTo(75 * u, 80 * u, 100 * u, 50 * u)
                lineTo(100 * u, 100 * u)
                lineTo(0f, 100 * u)
                close()
            }
            drawPath(ola, AguaPrimaria.copy(alpha = 0.15f))
        }
        Column(Modifier.padding(Espacio.lg), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                IconoCaja(Icons.Filled.WaterDrop, AguaPrimaria, Color.White, 40.dp, 22.dp, CircleShape)
                Text(
                    "HIDRATACIÓN",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AguaPrimaria,
                    modifier = Modifier.weight(1f)
                )
                Pildora("35 ml por kg", Color.White.copy(alpha = 0.7f), AguaOnFixed)
            }
            Column {
                Text(
                    "Tu meta de agua: ${Formatos.litros(estados.plan.aguaMl)} L",
                    style = MaterialTheme.typography.headlineLarge.copy(fontFamily = Outfit),
                    color = AguaOnFixed
                )
                Text(
                    "Unos ${estados.plan.vasos} vasos al día entre clases y horas de biblioteca.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = AguaOnFixedVariant,
                    modifier = Modifier.padding(top = Espacio.xs)
                )
            }
        }
    }
}

@Composable
private fun TarjetaEnergia(estados: OnboardingState) {
    Box(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(
            Brush.linearGradient(listOf(UpnGold, UpnGoldEnd), start = Offset.Zero, end = Offset.Infinite)
        )
    ) {
        Icon(
            Icons.Filled.Bolt, null,
            tint = UpnDark.copy(alpha = 0.1f),
            modifier = Modifier.align(Alignment.BottomEnd).offset(16.dp, 16.dp).size(110.dp)
        )
        Column(Modifier.padding(Espacio.lg), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                IconoCaja(Icons.Filled.Restaurant, UpnDark, UpnGold, 40.dp, 22.dp, CircleShape)
                Text(
                    "ENERGÍA DIARIA",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = UpnDark,
                    modifier = Modifier.weight(1f)
                )
                Pildora(estados.nivel.titulo, UpnDark, UpnGold)
            }
            Column {
                Text(
                    "${Formatos.miles(estados.plan.kcal)} kcal al día",
                    style = MaterialTheme.typography.headlineLarge,
                    color = UpnDark
                )
                Text(
                    "Para mantener tu energía y concentración en evaluaciones y trabajos en equipo.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = UpnDark.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = Espacio.xs)
                )
            }
            Row(Modifier.padding(top = Espacio.sm), horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                Macro("Proteínas", estados.plan.proteinasG, Modifier.weight(1f))
                Macro("Carbos", estados.plan.carbosG, Modifier.weight(1f))
                Macro("Grasas", estados.plan.grasasG, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Macro(nombre: String, gramos: Int, modifier: Modifier) {
    Column(
        modifier.clip(MaterialTheme.shapes.medium).background(Color.White.copy(alpha = 0.8f)).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(nombre, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("${gramos}g", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = UpnDark)
    }
}
