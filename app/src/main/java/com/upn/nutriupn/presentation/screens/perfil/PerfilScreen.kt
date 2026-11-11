package com.upn.nutriupn.presentation.screens.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.upn.nutriupn.presentation.common.Formatos
import com.upn.nutriupn.presentation.common.IconoCaja
import com.upn.nutriupn.presentation.common.ImagenApp
import com.upn.nutriupn.presentation.common.NutriCard
import com.upn.nutriupn.presentation.common.NutriTopBar
import com.upn.nutriupn.presentation.common.Pildora
import com.upn.nutriupn.ui.theme.AguaFixed
import com.upn.nutriupn.ui.theme.AguaPrimaria
import com.upn.nutriupn.ui.theme.Espacio
import com.upn.nutriupn.ui.theme.UpnBlack
import com.upn.nutriupn.ui.theme.UpnGold
import com.upn.nutriupn.ui.theme.UpnGoldText
import java.util.Locale

@Composable
fun PerfilScreen(
    viewModel: PerfilViewModel,
    onEditarPerfil: () -> Unit,
    onIrRecordatorios: () -> Unit,
    onIrGuias: () -> Unit,
    onSesionCerrada: () -> Unit
) {
    val state by viewModel.estados.collectAsState()
    val usuario = state.usuario

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        NutriTopBar(titulo = "Mi perfil UPN", supertitulo = "NutriUPN")

        if (state.isLoading || usuario == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = UpnGold)
            }
        } else Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Espacio.margen, vertical = Espacio.md),
            verticalArrangement = Arrangement.spacedBy(Espacio.md)
        ) {
            // Encabezado con foto, nombre y boton de editar
            NutriCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ImagenApp(
                            nombre = usuario.avatar,
                            forma = CircleShape,
                            descripcion = "Foto de perfil",
                            iconoAlterno = Icons.Filled.Person,
                            modifier = Modifier.size(72.dp).border(3.dp, UpnGold, CircleShape)
                        )
                        Spacer(Modifier.width(Espacio.md))
                        Column(Modifier.weight(1f)) {
                            Text(
                                usuario.nombre,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                usuario.correo,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(Espacio.xs))
                            Pildora("ODS 3 · Salud y Bienestar", fondo = AguaFixed, color = AguaPrimaria)
                        }
                    }
                    Button(
                        onClick = onEditarPerfil,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = UpnBlack, contentColor = UpnGold)
                    ) {
                        Icon(Icons.Filled.Edit, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(Espacio.sm))
                        Text("Editar perfil", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Datos del usuario
            Text("Datos del usuario", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (!state.perfilCompleto) {
                Text(
                    "Aún no completas tu perfil nutricional. Toca \"Editar perfil\" para calcular tus metas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                DatoCard(
                    titulo = "Peso actual",
                    valor = if (usuario.peso > 0) "${numero(usuario.peso)} kg" else "—",
                    icono = Icons.Filled.MonitorWeight,
                    modifier = Modifier.weight(1f)
                )
                DatoCard(
                    titulo = "Estatura",
                    valor = if (usuario.altura > 0) "${numero(usuario.altura)} cm" else "—",
                    icono = Icons.Filled.Straighten,
                    detalle = state.imc?.let {
                        "IMC: ${String.format(Locale.US, "%.1f", it)} (${Formatos.categoriaImc(it)})"
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                DatoCard(
                    titulo = "Edad",
                    valor = if (usuario.edad > 0) "${usuario.edad} años" else "—",
                    icono = Icons.Filled.Cake,
                    detalle = "Universitario UPN",
                    modifier = Modifier.weight(1f)
                )
                DatoCard(
                    titulo = "Nivel de actividad",
                    valor = usuario.nivelActividad,
                    icono = Icons.AutoMirrored.Filled.DirectionsRun,
                    modifier = Modifier.weight(1f)
                )
            }

            // Metas actuales del plan
            Text("Metas actuales del plan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            MetaCard(
                titulo = "META DE CALORÍAS",
                valor = "${Formatos.miles(usuario.metaKcal)} kcal / día",
                icono = Icons.Filled.LocalFireDepartment,
                fondoIcono = UpnGold,
                tinteIcono = UpnBlack
            )
            MetaCard(
                titulo = "META DE HIDRATACIÓN",
                valor = "${Formatos.litros(usuario.metaAguaMl)} L / día",
                icono = Icons.Filled.WaterDrop,
                fondoIcono = AguaFixed,
                tinteIcono = AguaPrimaria,
                detalle = "~${usuario.metaAguaMl / 250} vasos al día"
            )

            // Opciones y configuracion
            Text("Opciones y configuración", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            NutriCard(Modifier.fillMaxWidth()) {
                OpcionItem("Recordatorios y notificaciones", "Agua y comidas", Icons.Filled.Notifications, onIrRecordatorios)
                OpcionItem("Guías nutricionales", "Tips y favoritos guardados", Icons.AutoMirrored.Filled.MenuBook, onIrGuias)
            }

            Button(
                onClick = { viewModel.cerrarSesion(onSesionCerrada) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(Espacio.sm))
                Text("Cerrar sesión", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(Espacio.md))
        }
    }
}

@Composable
private fun DatoCard(
    titulo: String,
    valor: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    detalle: String? = null
) {
    NutriCard(modifier) {
        Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    titulo,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Icon(icono, null, tint = UpnGoldText, modifier = Modifier.size(16.dp))
            }
            Text(valor, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (detalle != null) {
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MetaCard(
    titulo: String,
    valor: String,
    icono: ImageVector,
    fondoIcono: androidx.compose.ui.graphics.Color,
    tinteIcono: androidx.compose.ui.graphics.Color,
    detalle: String? = null
) {
    NutriCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(Espacio.md), verticalAlignment = Alignment.CenterVertically) {
            IconoCaja(icono, fondo = fondoIcono, tinte = tinteIcono)
            Spacer(Modifier.width(Espacio.md))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(valor, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            if (detalle != null) {
                Text(detalle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun OpcionItem(titulo: String, subtitulo: String, icono: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(Espacio.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoCaja(
            icono,
            fondo = MaterialTheme.colorScheme.surfaceContainerLow,
            tinte = MaterialTheme.colorScheme.onSurfaceVariant,
            tamano = 36.dp,
            tamanoIcono = 18.dp
        )
        Spacer(Modifier.width(Espacio.md))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** 68.0 -> "68", 68.5 -> "68.5" */
private fun numero(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toInt().toString() else valor.toString()
