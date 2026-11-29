package com.upn.nutriupn.presentation.screens.inicio

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.model.TipoComida
import com.upn.nutriupn.presentation.common.AvatarUsuario
import com.upn.nutriupn.presentation.common.CampanaNotificaciones
import com.upn.nutriupn.presentation.common.Formatos
import com.upn.nutriupn.presentation.common.HaloDecorativo
import com.upn.nutriupn.presentation.common.IconoCaja
import com.upn.nutriupn.presentation.common.ImagenApp
import com.upn.nutriupn.presentation.common.NutriCard
import com.upn.nutriupn.presentation.common.NutriTopBar
import com.upn.nutriupn.presentation.common.Pildora
import com.upn.nutriupn.presentation.common.PuntoColor
import com.upn.nutriupn.presentation.common.imagenPorNombre
import com.upn.nutriupn.presentation.event.InicioEvent
import com.upn.nutriupn.ui.theme.Espacio
import com.upn.nutriupn.ui.theme.Outfit
import com.upn.nutriupn.ui.theme.Sky100
import com.upn.nutriupn.ui.theme.Sky200
import com.upn.nutriupn.ui.theme.Sky50
import com.upn.nutriupn.ui.theme.Sky600
import com.upn.nutriupn.ui.theme.Sky700
import com.upn.nutriupn.ui.theme.Sky800
import com.upn.nutriupn.ui.theme.Sky900
import com.upn.nutriupn.ui.theme.UpnBlack
import com.upn.nutriupn.ui.theme.UpnGold

@Composable
fun InicioScreen(
    viewModel: InicioViewModel,
    onIrComidas: () -> Unit,
    onIrPerfil: () -> Unit,
    onIrRecordatorios: () -> Unit
) {
    val estados by viewModel.estados.collectAsState()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        NutriTopBar(
            titulo = "Inicio",
            supertitulo = "NutriUPN",
            acciones = {
                CampanaNotificaciones(onIrRecordatorios)
                AvatarUsuario(estados.usuario?.avatar, onIrPerfil)
            }
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = Espacio.margen).padding(top = Espacio.sm, bottom = Espacio.lg),
            verticalArrangement = Arrangement.spacedBy(Espacio.md)
        ) {
            Saludo(estados.usuario?.primerNombre.orEmpty())
            TarjetaHidratacion(estados) { viewModel.onEvento(InicioEvent.OnAgregarAgua(it)) }
            ResumenComidas(estados, onIrComidas)
            TarjetaTip()
        }
    }

    if (estados.mostrarAvisoMeta) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvento(InicioEvent.OnCerrarAvisoMeta) },
            icon = { Icon(Icons.Filled.WaterDrop, null, tint = Sky700) },
            title = { Text("¡Meta cumplida!") },
            text = { Text("La meta diaria ha sido alcanzada") },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvento(InicioEvent.OnCerrarAvisoMeta) }) {
                    Text("Entendido")
                }
            }
        )
    }
}

@Composable
private fun Saludo(nombre: String) {
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pildora(
                "UPN · Sede Lima Centro", UpnGold.copy(alpha = 0.15f), UpnBlack,
                icono = Icons.Filled.LocationOn, borde = UpnGold.copy(alpha = 0.3f)
            )
            Spacer(Modifier.weight(1f))
            Text(
                Formatos.FECHA_LARGA,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.padding(start = Espacio.sm)
            )
        }
        Text(
            "¡Hola, $nombre! 👋",
            style = MaterialTheme.typography.headlineLarge,
            color = UpnBlack,
            modifier = Modifier.padding(top = Espacio.xs)
        )
        Text(
            "Tu combustible cognitivo para hoy está rindiendo al 100%.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun mensajeHidratacion(porcentaje: Int): Pair<String, String> = when {
    porcentaje >= 100 -> "¡Meta cumplida! Tu cerebro te lo agradece para tu clase de las " to "."
    porcentaje >= 75 -> "¡Ya casi llegas! Mantén tu cerebro hidratado para tu clase de las " to "."
    porcentaje >= 50 -> "¡Vas a la mitad! Mantén tu cerebro hidratado para tu clase de las " to "."
    else -> "¡Empieza a hidratarte! Mantén tu cerebro listo para tu clase de las " to "."
}

@Composable
private fun TarjetaHidratacion(estados: InicioState, onAgregar: (Int) -> Unit) {
    val avance by animateFloatAsState(estados.avanceAgua, tween(700), label = "avanceAgua")
    val metaCumplida = estados.porcentajeAgua >= 100

    NutriCard(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Box {
            HaloDecorativo(Sky200.copy(alpha = 0.35f), Modifier.align(Alignment.TopEnd).offset(48.dp, (-48).dp).size(192.dp))
            HaloDecorativo(UpnGold.copy(alpha = 0.2f), Modifier.align(Alignment.BottomStart).offset((-40).dp, 40.dp).size(176.dp))
            Column(Modifier.padding(Espacio.lg), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconoCaja(Icons.Filled.WaterDrop, Sky100, Sky700, 32.dp, 20.dp, CircleShape)
                    Spacer(Modifier.width(Espacio.sm))
                    Text(
                        "Hidratación Diaria",
                        style = MaterialTheme.typography.headlineSmall,
                        color = UpnBlack,
                        modifier = Modifier.weight(1f)
                    )
                    if (metaCumplida) {
                        Pildora("¡Meta cumplida! 🎉", UpnGold, UpnBlack, estilo = MaterialTheme.typography.labelMedium)
                    } else {
                        Pildora(
                            "${estados.porcentajeAgua}% alcanzado", Sky100, Sky900,
                            borde = Sky200, estilo = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                Box(Modifier.padding(vertical = Espacio.sm).size(192.dp), contentAlignment = Alignment.Center) {
                    val pista = MaterialTheme.colorScheme.surfaceContainer
                    Canvas(Modifier.fillMaxSize()) {
                        val grosor = size.width * 12f / 160f
                        val inset = grosor / 2 + size.width * (80f - 68f - 6f) / 160f
                        val lado = size.width - inset * 2
                        val origen = Offset(inset, inset)
                        drawArc(pista, 0f, 360f, false, origen, Size(lado, lado), style = Stroke(grosor))
                        drawArc(Sky600, -90f, 360f * avance, false, origen, Size(lado, lado), style = Stroke(grosor, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(40.dp).background(Sky50, CircleShape).border(1.dp, Sky100, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Opacity, null, tint = Sky600, modifier = Modifier.size(22.dp))
                        }
                        Text(
                            "${Formatos.litros(estados.consumoAguaMl)} L",
                            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = Outfit, lineHeight = 36.sp),
                            color = UpnBlack,
                            modifier = Modifier.padding(top = Espacio.xs)
                        )
                        Text(
                            "de ${Formatos.litros(estados.metaAguaMl)} L meta",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                val (inicio, fin) = mensajeHidratacion(estados.porcentajeAgua)
                Text(
                    buildAnnotatedString {
                        append(inicio)
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Sky800)) { append("3:00 PM") }
                        append(fin)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 280.dp).padding(bottom = Espacio.md)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                    OutlinedButton(
                        onClick = { onAgregar(250) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Sky200),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Sky50, contentColor = Sky800)
                    ) {
                        Icon(Icons.Filled.LocalCafe, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(Espacio.sm))
                        Text("+250 ml", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onAgregar(500) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Sky700, contentColor = Color.White)
                    ) {
                        Icon(Icons.Filled.LocalDrink, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(Espacio.sm))
                        Text("+500 ml", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumenComidas(estados: InicioState, onIrComidas: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.sm), modifier = Modifier.padding(top = Espacio.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.RestaurantMenu, null, tint = UpnGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(Espacio.sm))
            Text(
                "Comidas del Día",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = UpnBlack,
                modifier = Modifier.weight(1f)
            )
            Text(
                "${Formatos.miles(estados.kcalConsumidas)} / ${Formatos.miles(estados.metaKcal)} kcal",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TipoComida.entries.forEach { tipo ->
            FilaComida(tipo, estados.comidas.filter { it.tipo == tipo }, onIrComidas)
        }
    }
}

@Composable
private fun FilaComida(tipo: TipoComida, comidas: List<Comida>, onIrComidas: () -> Unit) {
    val registradas = comidas.filter { it.completada }
    val ultima = registradas.lastOrNull()
    val pendiente = comidas.firstOrNull { !it.completada }
    val nombre = ultima?.resumen ?: pendiente?.resumen ?: "Sin registrar"
    val kcal = registradas.sumOf { it.kcal }
    val detalle = when {
        ultima != null && tipo == TipoComida.SNACKS -> "$kcal kcal registradas"
        ultima != null -> "$kcal kcal consumidas"
        pendiente != null -> "Meta: ${pendiente.metaKcal} kcal"
        else -> "Aún no registrado"
    }
    NutriCard(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Row(Modifier.padding(Espacio.md), verticalAlignment = Alignment.CenterVertically) {
            val imagen = ultima?.imagenResumen
            if (imagenPorNombre(imagen) != null) {
                ImagenApp(imagen, Modifier.size(56.dp), MaterialTheme.shapes.medium)
            } else {
                IconoCaja(
                    Icons.Filled.DinnerDining, MaterialTheme.colorScheme.surfaceContainer,
                    MaterialTheme.colorScheme.onSurfaceVariant, 56.dp, 26.dp
                )
            }
            Spacer(Modifier.width(Espacio.md))
            Column(Modifier.weight(1f)) {
                Text(
                    tipo.titulo.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    nombre,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 18.sp, lineHeight = 24.sp),
                    color = UpnBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(Espacio.sm))
            EstadoComida(tipo, ultima != null, onIrComidas)
        }
    }
}

@Composable
private fun EstadoComida(tipo: TipoComida, registrada: Boolean, onIrComidas: () -> Unit) {
    when {
        tipo == TipoComida.SNACKS -> Row(
            Modifier.clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onIrComidas)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Add, null, tint = UpnBlack, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(Espacio.xs))
            Text("Snack", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = UpnBlack)
        }
        registrada -> Pildora(
            "Completado", UpnGold.copy(alpha = 0.2f), UpnBlack,
            icono = Icons.Filled.Check, borde = UpnGold.copy(alpha = 0.5f)
        )
        else -> Pildora(
            "Pendiente", MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurfaceVariant,
            icono = Icons.Filled.HourglassTop, borde = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.clickable(onClick = onIrComidas)
        )
    }
}

@Composable
private fun TarjetaTip() {
    NutriCard(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        borde = UpnGold.copy(alpha = 0.3f)
    ) {
        Box(
            Modifier.background(
                Brush.linearGradient(
                    listOf(Color(0xE6FFFBEB), MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.colorScheme.surfaceContainer)
                )
            )
        ) {
            HaloDecorativo(UpnGold.copy(alpha = 0.2f), Modifier.align(Alignment.BottomEnd).offset(24.dp, 24.dp).size(128.dp))
            Row(Modifier.padding(Espacio.lg), horizontalArrangement = Arrangement.spacedBy(Espacio.md)) {
                Box(
                    Modifier.size(56.dp).background(UpnGold.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconoCaja(Icons.Filled.Lightbulb, UpnGold, UpnBlack, 48.dp, 26.dp, CircleShape)
                }
                Column(verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                        Text(
                            "TIP DEL DÍA PARA ESTUDIANTES",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = UpnBlack,
                            modifier = Modifier.weight(1f)
                        )
                        PuntoColor(UpnGold, 6.dp)
                        Text("ODS 3", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("No te saltes el desayuno antes de tu examen. ") }
                            append("Una ingesta adecuada de carbohidratos complejos mejora tu concentración y memoria en un ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, background = UpnGold)) { append(" 25% ") }
                            append(".")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = UpnBlack
                    )
                }
            }
        }
    }
}
