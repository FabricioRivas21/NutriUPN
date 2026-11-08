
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

private val Amarillo = Color(0xFFFFB900)
private val Verde = Color(0xFF006B60)
private val Turquesa = Color(0xFF83EDE0)
private val Fondo = Color(0xFFF7F8FA)
private val GrisClaro = Color(0xFFF0F1F3)
private val GrisTexto = Color(0xFF62646A)
private val Negro = Color(0xFF171717)
private val Dorado = Color(0xFF8A6100)

@Composable
fun RecordatoriosScreen(
    onAtras: () -> Unit
) {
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

    var aguaRegistrada by remember {
        mutableIntStateOf(
            preferencias.getInt("agua_registrada", 1000)
        )
    }

    var mostrarGuardado by remember {
        mutableStateOf(false)
    }

    val metaAgua = 2500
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
        // ENCABEZADO
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Fondo)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onAtras) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Negro
                )
            }

            Box(
                modifier = Modifier
                    .size(29.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Negro),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.WaterDrop,
                    contentDescription = "NutriUPN",
                    tint = Amarillo,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(Modifier.width(7.dp))

            Column {
                Text(
                    "NutriUPN",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dorado
                )
                Text(
                    "CAMPUS SALUDABLE",
                    fontSize = 6.sp,
                    color = GrisTexto
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                "Recordatorios Y Notificaciones",
                modifier = Modifier.weight(1f),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Negro,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                color = Dorado,
                shape = CircleShape
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Perfil",
                    tint = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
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
                    containerColor = Color.White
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
                            Color(0xFFFFE1AD),
                            Negro,
                            49
                        )

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Text(
                                "💧 ¡Hora de hidratarte! Llevas ${formatoLitros(aguaRegistrada)} L de 2.5 L",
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
                            trackColor = Color(0xFFE8EAEC)
                        )

                        Button(
                            onClick = {
                                aguaRegistrada =
                                    (aguaRegistrada + 250).coerceAtMost(metaAgua)

                                preferencias.edit()
                                    .putInt(
                                        "agua_registrada",
                                        aguaRegistrada
                                    )
                                    .apply()
                            },
                            enabled = aguaRegistrada < metaAgua,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Verde,
                                contentColor = Color.White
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
                        descripcion = "Recibe alertas para cumplir tu meta de 2.5 L al día",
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
                        color = Color(0xFFE8EAEC)
                    )

                    FilaInterruptor(
                        titulo = "Recordatorios de comidas",
                        descripcion = "Alertas antes del inicio de tus horarios de Desayuno, Almuerzo y Cena",
                        icono = Icons.Default.LocalDining,
                        fondoIcono = Color(0xFFFFDFAB),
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
                    fondoIcono = Color(0xFFE3E4E7),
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
                    color = Color(0xFFE0F5ED),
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
            containerColor = Color.White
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
                checkedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFDFE2E5),
                uncheckedThumbColor = Color.White,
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
