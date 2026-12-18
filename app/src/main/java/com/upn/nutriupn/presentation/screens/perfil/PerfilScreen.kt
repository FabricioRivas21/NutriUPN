package com.upn.nutriupn.presentation.screens.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.upn.nutriupn.domain.model.NivelActividad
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
import com.upn.nutriupn.presentation.event.PerfilEvent
import com.upn.nutriupn.ui.theme.Espacio
import com.upn.nutriupn.ui.theme.MdOnPrimaryFixed
import com.upn.nutriupn.ui.theme.MdPrimaryFixed
import com.upn.nutriupn.ui.theme.UpnDark
import com.upn.nutriupn.ui.theme.UpnGold
import java.util.Locale

@Composable
fun PerfilScreen(
    viewModel: PerfilViewModel,
    onEditarPerfil: () -> Unit,
    onIrRecordatorios: () -> Unit,
    onIrGuias: () -> Unit,
    onIrComidas: () -> Unit,
    onSesionCerrada: () -> Unit
) {
    val estados by viewModel.estados.collectAsState()

    LaunchedEffect(estados.sesionCerrada) {
        if (estados.sesionCerrada) {
            viewModel.onEvento(PerfilEvent.OnSesionCerradaConsumida)
            onSesionCerrada()
        }
    }

    if (estados.confirmarCierre) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvento(PerfilEvent.OnCancelarCerrarSesion) },
            icon = { Icon(Icons.AutoMirrored.Filled.Logout, null) },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Tus datos se quedan guardados. Podrás volver a entrar con tu correo institucional.") },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvento(PerfilEvent.OnCerrarSesion) }) { Text("Cerrar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvento(PerfilEvent.OnCancelarCerrarSesion) }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            NutriTopBar(
                titulo = "Mi perfil",
                supertitulo = "NutriUPN",
                acciones = {
                    CampanaNotificaciones(onIrRecordatorios)
                    AvatarUsuario(estados.usuario?.avatar, onClick = {})
                }
            )
        },
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        if (estados.usuario != null) {
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                    .padding(horizontal = Espacio.margen).padding(top = Espacio.md, bottom = Espacio.lg),
                verticalArrangement = Arrangement.spacedBy(Espacio.md)
            ) {
                TarjetaUsuario(estados, onEditarPerfil)
                if (estados.perfilCompleto) {
                    DatosUsuario(estados)
                } else {
                    AvisoPerfil(onEditarPerfil)
                }
                Metas(estados)
                Opciones(estados, onIrRecordatorios, onIrGuias, onIrComidas)
                Button(
                    onClick = { viewModel.onEvento(PerfilEvent.OnPedirCerrarSesion) },
                    modifier = Modifier.fillMaxWidth().padding(top = Espacio.sm).height(48.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Espacio.sm))
                    Text("Cerrar sesión", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun FotoPerfil(estados: PerfilState) {
    val usuario = estados.usuario ?: return
    Box {
        Box(
            Modifier.size(80.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape).padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (imagenPorNombre(usuario.avatar) != null) {
                ImagenApp(usuario.avatar, Modifier.fillMaxSize(), CircleShape, "Foto de ${usuario.nombre}")
            } else {
                Box(
                    Modifier.fillMaxSize().background(UpnDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        estados.iniciales,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = UpnGold
                    )
                }
            }
        }
        Box(
            Modifier.align(Alignment.BottomEnd).size(22.dp)
                .background(MaterialTheme.colorScheme.inverseSurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.School, null, tint = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun TarjetaUsuario(estados: PerfilState, onEditar: () -> Unit) {
    val usuario = estados.usuario ?: return
    NutriCard(Modifier.fillMaxWidth()) {
        Box {
            HaloDecorativo(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                Modifier.align(Alignment.TopEnd).offset(48.dp, (-48).dp).size(144.dp)
            )
            Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.md)) {
                    FotoPerfil(estados)
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                            Text(
                                usuario.nombre,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(Icons.Filled.Verified, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        estados.codigo?.let {
                            Text(
                                "CÓDIGO: $it",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            usuario.correo,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Pildora(
                            "ODS 3 Salud y Bienestar",
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f),
                            MaterialTheme.colorScheme.onTertiaryContainer,
                            icono = Icons.Filled.Eco,
                            modifier = Modifier.padding(top = Espacio.sm)
                        )
                    }
                }
                Button(
                    onClick = onEditar,
                    modifier = Modifier.fillMaxWidth().padding(top = Espacio.xs).height(44.dp),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {
                    Icon(Icons.Filled.Edit, null, tint = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(Espacio.sm))
                    Text("Editar perfil", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun AvisoPerfil(onCompletar: () -> Unit) {
    NutriCard(Modifier.fillMaxWidth(), color = MdPrimaryFixed, borde = MdPrimaryFixed) {
        Row(
            Modifier.clickable(onClick = onCompletar).padding(Espacio.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Espacio.sm)
        ) {
            IconoCaja(Icons.Filled.MonitorWeight, UpnDark, UpnGold, 40.dp, 22.dp)
            Column(Modifier.weight(1f)) {
                Text("Completa tu perfil", style = MaterialTheme.typography.labelLarge, color = MdOnPrimaryFixed)
                Text(
                    "Ingresa tu peso, estatura y edad para calcular tus metas reales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MdOnPrimaryFixed
                )
            }
            Icon(Icons.Filled.ChevronRight, null, tint = MdOnPrimaryFixed)
        }
    }
}

@Composable
private fun EncabezadoSeccion(titulo: String, extra: String?, colorExtra: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Row(Modifier.fillMaxWidth().padding(horizontal = Espacio.xs), verticalAlignment = Alignment.CenterVertically) {
        Text(
            titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (extra != null) {
            Text(extra, style = MaterialTheme.typography.labelSmall, color = colorExtra)
        }
    }
}

@Composable
private fun DatosUsuario(estados: PerfilState) {
    val usuario = estados.usuario ?: return
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
        EncabezadoSeccion("Mis datos", "Ciclo 2026-II")
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
            CeldaMetrica("Peso actual", Icons.Filled.MonitorWeight, entero(usuario.peso), "kg", Modifier.weight(1f)) {
                Text("Actualízalo cada mes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            CeldaMetrica("Estatura", Icons.Filled.Straighten, entero(usuario.altura), "cm", Modifier.weight(1f)) {
                estados.imc?.let { imc ->
                    Text(
                        String.format(Locale.US, "IMC: %.1f (%s)", imc, Formatos.categoriaImc(imc)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
            CeldaMetrica("Edad", Icons.Filled.Cake, usuario.edad.toString(), "años", Modifier.weight(1f)) {
                Text("Estudiante UPN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            NutriCard(Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.padding(Espacio.md)) {
                    CabeceraCelda("Nivel de actividad", Icons.AutoMirrored.Filled.DirectionsRun, MdPrimaryFixed, MdOnPrimaryFixed)
                    Text(
                        estados.nivel.titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.padding(top = Espacio.sm)
                    )
                    if (estados.nivel == NivelActividad.MODERADO) {
                        Pildora(
                            "Recomendado",
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                            MaterialTheme.colorScheme.onPrimaryContainer,
                            forma = MaterialTheme.shapes.extraSmall,
                            modifier = Modifier.padding(top = Espacio.xs)
                        )
                    } else {
                        Text(
                            estados.nivel.descripcion,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            modifier = Modifier.padding(top = Espacio.xs)
                        )
                    }
                }
            }
        }
    }
}

private fun entero(valor: Double) = Math.round(valor).toString()

@Composable
private fun CabeceraCelda(etiqueta: String, icono: ImageVector, fondo: Color, tinte: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        IconoCaja(icono, fondo, tinte, 28.dp, 18.dp, MaterialTheme.shapes.small)
    }
}

@Composable
private fun CeldaMetrica(
    etiqueta: String,
    icono: ImageVector,
    valor: String,
    unidad: String,
    modifier: Modifier,
    pie: @Composable () -> Unit
) {
    NutriCard(modifier.fillMaxHeight()) {
        Column(Modifier.padding(Espacio.md)) {
            CabeceraCelda(etiqueta, icono, MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface)
            Text(
                buildAnnotatedString {
                    append(valor)
                    withStyle(
                        MaterialTheme.typography.labelMedium.toSpanStyle().copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ) { append(" $unidad") }
                },
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = Espacio.sm)
            )
            Box(Modifier.padding(top = Espacio.xs)) { pie() }
        }
    }
}

@Composable
private fun ValorMeta(etiqueta: String, valor: String, unidad: String) {
    Column {
        Text(
            etiqueta.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Espacio.xs)) {
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(
                unidad,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}

@Composable
private fun Metas(estados: PerfilState) {
    val plan = estados.plan
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
        EncabezadoSeccion("Metas de mi plan", "Por día", MaterialTheme.colorScheme.primary)
        NutriCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                    IconoCaja(
                        Icons.Filled.LocalFireDepartment, MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.onPrimaryContainer, 40.dp, 22.dp
                    )
                    Box(Modifier.weight(1f)) { ValorMeta("Meta de calorías", Formatos.miles(plan.kcal), "kcal / día") }
                    Pildora("Objetivo UPN", MdPrimaryFixed, MdOnPrimaryFixed)
                }
                Row(Modifier.fillMaxWidth().padding(top = Espacio.sm), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextoMacro("Proteínas", plan.proteinasG)
                    TextoMacro("Carbohidratos", plan.carbosG)
                    TextoMacro("Grasas", plan.grasasG)
                }
                val inversa = MaterialTheme.colorScheme.inverseSurface
                val contenedor = MaterialTheme.colorScheme.primaryContainer
                val contorno = MaterialTheme.colorScheme.outline
                Row(
                    Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Box(Modifier.weight(20f).fillMaxHeight().background(inversa))
                    Box(Modifier.weight(50f).fillMaxHeight().background(contenedor))
                    Box(Modifier.weight(30f).fillMaxHeight().background(contorno))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Leyenda("Prot 20%", inversa)
                    Leyenda("Carbs 50%", contenedor)
                    Leyenda("Grasas 30%", contorno)
                }
            }
        }
        NutriCard(Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(Espacio.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Espacio.sm)
            ) {
                IconoCaja(
                    Icons.Filled.WaterDrop, MaterialTheme.colorScheme.tertiaryContainer,
                    MaterialTheme.colorScheme.onTertiaryContainer, 40.dp, 22.dp
                )
                Box(Modifier.weight(1f)) { ValorMeta("Meta de hidratación", "${Formatos.litros(plan.aguaMl)} L", "/ día") }
                Pildora(
                    "Hoy: ${Formatos.litros(estados.consumoAguaMl)} L",
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun TextoMacro(nombre: String, gramos: Int) {
    Text(
        buildAnnotatedString {
            append("$nombre: ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${gramos}g") }
        },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun Leyenda(texto: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Espacio.xs)) {
        PuntoColor(color)
        Text(texto, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Opciones(
    estados: PerfilState,
    onIrRecordatorios: () -> Unit,
    onIrGuias: () -> Unit,
    onIrComidas: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
        EncabezadoSeccion("Opciones", null)
        NutriCard(Modifier.fillMaxWidth()) {
            FilaOpcion(
                Icons.Filled.NotificationsActive, "Recordatorios y notificaciones",
                "Agua y horarios de comida",
                onIrRecordatorios
            )
            HorizontalDivider(Modifier.padding(horizontal = Espacio.md), color = MaterialTheme.colorScheme.surfaceContainerHigh)
            FilaOpcion(
                Icons.Outlined.BookmarkBorder, "Mis guías favoritas",
                when (estados.totalFavoritos) {
                    0 -> "Aún no guardas ninguna"
                    1 -> "1 guía guardada"
                    else -> "${estados.totalFavoritos} guías guardadas"
                },
                onIrGuias
            )
            HorizontalDivider(Modifier.padding(horizontal = Espacio.md), color = MaterialTheme.colorScheme.surfaceContainerHigh)
            FilaOpcion(
                Icons.Filled.Restaurant, "Mis comidas",
                "Registra y revisa lo que comes hoy",
                onIrComidas
            )
        }
    }
}

@Composable
private fun FilaOpcion(icono: ImageVector, titulo: String, subtitulo: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(Espacio.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espacio.sm)
    ) {
        IconoCaja(
            icono, MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface,
            36.dp, 20.dp, MaterialTheme.shapes.small
        )
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}
