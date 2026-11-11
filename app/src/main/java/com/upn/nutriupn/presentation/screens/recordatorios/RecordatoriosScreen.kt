
package com.upn.nutriupn.presentation.screens.recordatorios

import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.upn.nutriupn.presentation.common.NutriTopBar
import com.upn.nutriupn.ui.theme.MdOnSurfaceVariant
import com.upn.nutriupn.ui.theme.MdPrimaryFixed
import com.upn.nutriupn.ui.theme.MdSurface
import com.upn.nutriupn.ui.theme.MdSurfaceContainerHigh
import com.upn.nutriupn.ui.theme.MdSurfaceContainerHighest
import com.upn.nutriupn.ui.theme.MdSurfaceContainerLow
import com.upn.nutriupn.ui.theme.MdSurfaceContainerLowest
import com.upn.nutriupn.ui.theme.MdTertiary
import com.upn.nutriupn.ui.theme.MdTertiaryContainer
import com.upn.nutriupn.ui.theme.MdTertiaryFixed
import com.upn.nutriupn.ui.theme.UpnBlack
import com.upn.nutriupn.ui.theme.UpnGold
import com.upn.nutriupn.ui.theme.UpnGoldText
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// Alias a los colores del tema (ui/theme/Color.kt), para que la pantalla siga el diseno comun
private val Amarillo = UpnGold
private val Verde = MdTertiary
private val Turquesa = MdTertiaryContainer
private val Fondo = MdSurface
private val GrisClaro = MdSurfaceContainerLow
private val GrisTexto = MdOnSurfaceVariant
private val Negro = UpnBlack
private val Dorado = UpnGoldText
private val Blanco = MdSurfaceContainerLowest

@Composable
fun RecordatoriosScreen(
    viewModel: RecordatoriosViewModel,
    onAtras: () -> Unit
) {
    val estadoAgua by viewModel.estados.collectAsState()
    val contexto = LocalContext.current

    val preferencias = remember(contexto) {
        contexto.getSharedPreferences(
            "nutriupn_recordatorios",
            Context.MODE_PRIVATE
        )
    }

    var aguaActiva by remember {
        mutableStateOf(preferencias.getBoolean("agua", true))
    }

    var comidasActivas by remember {
        mutableStateOf(preferencias.getBoolean("comidas", true))
    }

    var modoSilencioso by remember {
        mutableStateOf(preferencias.getBoolean("silencioso", false))
    }

    var frecuencia by remember {
        mutableIntStateOf(preferencias.getInt("frecuencia", 2))
    }

    var horaInicio by remember {
        mutableStateOf(
            preferencias.getString("inicio", "08:00") ?: "08:00"
        )
    }

    var horaFin by remember {
        mutableStateOf(
            preferencias.getString("fin", "20:00") ?: "20:00"
        )
    }

    // El agua viene de la misma base que Inicio (antes era un contador aparte)
    val aguaRegistrada = estadoAgua.consumoAguaMl

    var mostrarGuardado by remember {
        mutableStateOf(false)
    }

    val metaAgua = estadoAgua.metaAguaMl
    val progreso = (aguaRegistrada.toFloat() / metaAgua)
        .coerceIn(0f, 1f)

    fun seleccionarHora(
        actual: String,
        alElegir: (String) -> Unit
    ) {
        val partes = actual.split(":")
        val hora = partes.getOrNull(0)?.toIntOrNull() ?: 8
        val minuto = partes.getOrNull(1)?.toIntOrNull() ?: 0

        TimePickerDialog(
            contexto,
            { _, h, m ->
                alElegir(
                    String.format(Locale.US, "%02d:%02d", h, m)
                )
                mostrarGuardado = false
            },
            hora,
            minuto,
            false
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        NutriTopBar(
            titulo = "Recordatorios y notificaciones",
            supertitulo = "NutriUPN",
            onAtras = onAtras
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(6.dp))

            // CENTRO DE ALERTAS
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(Amarillo, CircleShape)
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    "CENTRO DE ALERTAS UPN",
                    fontSize = 13.sp,
                    color = GrisTexto,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = Turquesa,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        "ODS 3 Salud",
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        ),
                        color = Verde,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }

            Text(
                "Sincroniza tus hábitos de bienestar con tu jornada universitaria.",
                fontSize = 13.sp,
                color = GrisTexto,
                lineHeight = 19.sp
            )

            // TARJETA DE ALERTA DE AGUA
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconoCuadrado(
                            Icons.Default.WaterDrop,
                            Turquesa,
                            Verde,
                            30
                        )

                        Spacer(Modifier.width(9.dp))

                        Text(
                            "NutriUPN • Sistema",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(Verde, CircleShape)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(
                            "Ahora",
                            fontSize = 12.sp,
                            color = GrisTexto
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Top
                    ) {
                        IconoCuadrado(
                            Icons.Default.NotificationsActive,
                            MdPrimaryFixed,
                            Negro,
                            49
                        )

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Text(
                                "💧 ¡Hora de hidratarte! Llevas ${formatoLitros(aguaRegistrada)} L de ${formatoLitros(metaAgua)} L",
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Negro
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                "Mantente enfocado en clase. Registra tu avance con un toque.",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = GrisTexto
                            )
                        }
                    }

                    Spacer(Modifier.height(3.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progreso },
                            modifier = Modifier
                                .weight(1f)
                                .height(9.dp)
                                .clip(CircleShape),
                            color = Verde,
                            trackColor = MdSurfaceContainerHigh
                        )

                        Button(
                            onClick = { viewModel.sumarAgua(250) },
                            enabled = aguaRegistrada < metaAgua,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Verde,
                                contentColor = Blanco
                            ),
                            contentPadding = PaddingValues(
                                horizontal = 11.dp,
                                vertical = 9.dp
                            )
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )

                            Spacer(Modifier.width(5.dp))

                            Text(
                                if (aguaRegistrada >= metaAgua)
                                    "Meta cumplida"
                                else
                                    "+250 ml registrado",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // ACTIVACIÓN DE RECORDATORIOS
            TarjetaBlanca {
                Column {
                    FilaInterruptor(
                        titulo = "Recordatorios de agua",
                        descripcion = "Recibe alertas para cumplir tu meta de ${formatoLitros(metaAgua)} L al día",
                        icono = Icons.Default.WaterDrop,
                        fondoIcono = Turquesa,
                        colorIcono = Negro,
                        activado = aguaActiva,
                        colorActivo = Verde,
                        onCambio = {
                            aguaActiva = it
                            mostrarGuardado = false
                        }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 18.dp),
                        color = MdSurfaceContainerHigh
                    )

                    FilaInterruptor(
                        titulo = "Recordatorios de comidas",
                        descripcion = "Alertas antes del inicio de tus horarios de Desayuno, Almuerzo y Cena",
                        icono = Icons.Default.LocalDining,
                        fondoIcono = MdPrimaryFixed,
                        colorIcono = Negro,
                        activado = comidasActivas,
                        colorActivo = Amarillo,
                        onCambio = {
                            comidasActivas = it
                            mostrarGuardado = false
                        }
                    )
                }
            }

            // RANGO DE HORAS
            TarjetaBlanca {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = Dorado
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "Rango de Horas",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = Negro
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        TarjetaHora(
                            etiqueta = "HORA DE INICIO",
                            hora = horaInicio,
                            icono = Icons.Default.WbSunny,
                            colorIcono = Dorado,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                seleccionarHora(horaInicio) {
                                    horaInicio = it
                                }
                            }
                        )

                        TarjetaHora(
                            etiqueta = "HORA DE FIN",
                            hora = horaFin,
                            icono = Icons.Default.NightsStay,
                            colorIcono = Verde,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                seleccionarHora(horaFin) {
                                    horaFin = it
                                }
                            }
                        )
                    }

                    val minutosInicio = minutosDelDia(horaInicio)
                    val minutosFin = minutosDelDia(horaFin)
                    val duracion = (
                            minutosFin - minutosInicio + 1440
                            ) % 1440

                    Surface(
                        color = GrisClaro,
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = Dorado
                            )

                            Spacer(Modifier.width(10.dp))

                            Text(
                                "Rango activo: ${hora12(horaInicio)} a ${hora12(horaFin)} (${
                                    if (duracion == 0) 24 else duracion / 60
                                } horas durante tu jornada académica).",
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = GrisTexto
                            )
                        }
                    }
                }
            }

            // FRECUENCIA
            TarjetaBlanca {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Alarm,
                            contentDescription = null,
                            tint = Dorado
                        )

                        Spacer(Modifier.width(9.dp))

                        Text(
                            "Frecuencia de Alertas",
                            modifier = Modifier.weight(1f),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Intervalo",
                            fontSize = 12.sp,
                            color = GrisTexto
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 2, 3).forEach { horas ->
                            val seleccionado = frecuencia == horas

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(49.dp)
                                    .clickable {
                                        frecuencia = horas
                                        mostrarGuardado = false
                                    },
                                color = if (seleccionado)
                                    Amarillo else GrisClaro,
                                shape = RoundedCornerShape(10.dp),
                                shadowElevation = if (seleccionado)
                                    3.dp else 0.dp
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Cada $horas h",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Negro
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // CAMPUS SILENCIOSO
            TarjetaBlanca {
                FilaInterruptor(
                    titulo = "Modo Campus Silencioso",
                    descripcion = "Silenciar durante clases y exámenes con selector de horario universitario.",
                    icono = Icons.Default.School,
                    fondoIcono = MdSurfaceContainerHigh,
                    colorIcono = GrisTexto,
                    activado = modoSilencioso,
                    colorActivo = Verde,
                    onCambio = {
                        modoSilencioso = it
                        mostrarGuardado = false
                    }
                )

                if (modoSilencioso) {
                    Spacer(Modifier.height(12.dp))

                    Text(
                        "La preferencia se guardará. La automatización del silencio se configurará en una siguiente etapa.",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Verde
                    )
                }
            }

            Spacer(Modifier.height(3.dp))

            // GUARDAR
            Button(
                onClick = {
                    preferencias.edit()
                        .putBoolean("agua", aguaActiva)
                        .putBoolean("comidas", comidasActivas)
                        .putBoolean("silencioso", modoSilencioso)
                        .putInt("frecuencia", frecuencia)
                        .putString("inicio", horaInicio)
                        .putString("fin", horaFin)
                        .apply()

                    mostrarGuardado = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Amarillo,
                    contentColor = Negro
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Icon(
                    Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.size(23.dp)
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    "Guardar preferencias",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (mostrarGuardado) {
                Surface(
                    color = MdTertiaryFixed,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Verde
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "Preferencias guardadas correctamente",
                            fontSize = 13.sp,
                            color = Verde
                        )
                    }
                }
            }

            Text(
                "Los horarios y preferencias se guardan en este dispositivo. Las notificaciones automáticas se implementarán posteriormente.",
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = GrisTexto
            )

            Spacer(Modifier.height(25.dp))
        }
    }
}

@Composable
private fun TarjetaBlanca(
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            content = contenido
        )
    }
}

@Composable
private fun IconoCuadrado(
    icono: ImageVector,
    fondo: Color,
    color: Color,
    tamano: Int
) {
    Box(
        modifier = Modifier
            .size(tamano.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icono,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(
                if (tamano >= 45) 26.dp else 20.dp
            )
        )
    }
}

@Composable
private fun FilaInterruptor(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    fondoIcono: Color,
    colorIcono: Color,
    activado: Boolean,
    colorActivo: Color,
    onCambio: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoCuadrado(
            icono,
            fondoIcono,
            colorIcono,
            48
        )

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                titulo,
                fontSize = 18.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            Spacer(Modifier.height(5.dp))

            Text(
                descripcion,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = GrisTexto
            )
        }

        Spacer(Modifier.width(5.dp))

        Switch(
            checked = activado,
            onCheckedChange = onCambio,
            colors = SwitchDefaults.colors(
                checkedTrackColor = colorActivo,
                checkedThumbColor = Blanco,
                uncheckedTrackColor = MdSurfaceContainerHighest,
                uncheckedThumbColor = Blanco,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun TarjetaHora(
    etiqueta: String,
    hora: String,
    icono: ImageVector,
    colorIcono: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(90.dp)
            .clickable(onClick = onClick),
        color = GrisClaro,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icono,
                    contentDescription = null,
                    tint = colorIcono,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    etiqueta,
                    fontSize = 10.sp,
                    color = GrisTexto,
                    maxLines = 1
                )
            }

            Text(
                hora12(hora),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Negro,
                maxLines = 1
            )
        }
    }
}

private fun minutosDelDia(hora: String): Int {
    val partes = hora.split(":")
    val h = partes.getOrNull(0)?.toIntOrNull() ?: 0
    val m = partes.getOrNull(1)?.toIntOrNull() ?: 0
    return h * 60 + m
}

private fun hora12(hora: String): String {
    val partes = hora.split(":")
    val h = partes.getOrNull(0)?.toIntOrNull() ?: 8
    val m = partes.getOrNull(1)?.toIntOrNull() ?: 0
    val periodo = if (h < 12) "AM" else "PM"
    val h12 = when (h % 12) {
        0 -> 12
        else -> h % 12
    }

    return String.format(
        Locale.US,
        "%02d:%02d %s",
        h12,
        m,
        periodo
    )
}

private fun formatoLitros(ml: Int): String {
    val litros = ml / 1000.0
    return String.format(Locale.US, "%.2f", litros)
        .trimEnd('0')
        .trimEnd('.')
}
