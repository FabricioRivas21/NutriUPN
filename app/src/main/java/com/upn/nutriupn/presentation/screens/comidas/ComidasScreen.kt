package com.upn.nutriupn.presentation.screens.comidas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.model.TipoComida
import com.upn.nutriupn.presentation.common.AvatarUsuario
import com.upn.nutriupn.presentation.common.CampanaNotificaciones
import com.upn.nutriupn.presentation.common.Formatos
import com.upn.nutriupn.presentation.common.ImagenApp
import com.upn.nutriupn.presentation.common.NutriCard
import com.upn.nutriupn.presentation.common.NutriTopBar
import com.upn.nutriupn.presentation.event.ComidasEvent
import com.upn.nutriupn.ui.theme.Espacio
import com.upn.nutriupn.ui.theme.UpnGold
import com.upn.nutriupn.ui.theme.UpnGoldText
import com.upn.nutriupn.ui.theme.UpnDark

@Composable
fun ComidasScreen(
    viewModel: ComidasViewModel,
    onIrPerfil: () -> Unit,
    onIrRecordatorios: () -> Unit
) {
    val estado by viewModel.estados.collectAsState()
    var mostrandoCarga by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1_500)
        mostrandoCarga = false
    }
    val emitir: (ComidasEvent) -> Unit = viewModel::onEvento
    val filtradas = estado.comidasDelDia.filter { it.completada }.filter {
        (estado.consultaAlimento.isBlank() || it.nombre.contains(estado.consultaAlimento, ignoreCase = true))
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        NutriTopBar(
            titulo = "Comidas",
            supertitulo = "NutriUPN",
            acciones = {
                CampanaNotificaciones(onIrRecordatorios)
                AvatarUsuario(estado.usuario?.avatar, onIrPerfil)
            }
        )
        Box(Modifier.weight(1f)) {
            if (mostrandoCarga) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = UpnGold)
                    Spacer(Modifier.height(Espacio.md))
                    Text("Cargando tus comidas…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = Espacio.margen, vertical = Espacio.md),
                verticalArrangement = Arrangement.spacedBy(Espacio.md)
            ) {
                item { ResumenDiario(estado) }
                item {
                    SelectorTipoComida(estado.comidaSeleccionada, estado.comidas) {
                        emitir(ComidasEvent.OnSeleccionarComida(it))
                    }
                }
                item {
                    OutlinedTextField(
                        value = estado.consultaAlimento,
                        onValueChange = { emitir(ComidasEvent.OnBuscarAlimentoChange(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { emitir(ComidasEvent.OnAbrirCamara) }) {
                                Icon(Icons.Default.CameraAlt, contentDescription = "Escanear plato con IA")
                            }
                        },
                        placeholder = { Text("Buscar alimento: quinua, arroz, pollo") },
                        shape = CircleShape
                    )
                }
                item {
                    RegistroRapido(
                        texto = estado.descripcionRapida,
                        cargando = estado.cargando,
                        mensajeError = estado.mensajeError,
                        mensajeExito = estado.mensajeExito,
                        onTextoChange = { emitir(ComidasEvent.OnDescripcionRapidaChange(it)) },
                        onRegistrar = { emitir(ComidasEvent.OnRegistrarRapido) }
                    )
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Schedule, null, tint = UpnGoldText)
                        Spacer(Modifier.width(Espacio.sm))
                        Text("Línea de tiempo del día", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                        Text("${estado.comidas.count { it.completada }} comidas registradas", color = UpnGoldText, style = MaterialTheme.typography.labelSmall, modifier = Modifier.clip(CircleShape).background(UpnGold.copy(alpha = .18f)).padding(horizontal = 9.dp, vertical = 5.dp))
                    }
                }
                if (filtradas.isEmpty()) {
                    item {
                        NutriCard(Modifier.fillMaxWidth()) {
                            Text(
                                if (estado.consultaAlimento.isBlank()) "Aún no hay comidas registradas"
                                else "No se encontraron comidas para “${estado.consultaAlimento}”",
                                Modifier.padding(Espacio.lg),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    item {
                        TimelineComidas(
                            comidas = filtradas,
                            seleccionada = estado.comidaSeleccionada,
                            cenaPendiente = estado.comidas.firstOrNull { it.tipo == TipoComida.CENA && !it.completada },
                            cenaRegistrada = estado.comidas.any { it.tipo == TipoComida.CENA && it.completada },
                            onEditar = { emitir(ComidasEvent.OnEditarComida(it.id)) },
                            onAgregar = { emitir(ComidasEvent.OnAgregarComida(TipoComida.CENA)) }
                        )
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
            FloatingActionButton(
                onClick = { emitir(ComidasEvent.OnAgregarComida()) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(Espacio.md).size(64.dp),
                containerColor = UpnGold,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) { Icon(Icons.Default.Add, contentDescription = "Agregar comida") }
        }
    }

    if (estado.mostrarConfirmarEliminar) {
        AlertDialog(
            onDismissRequest = { emitir(ComidasEvent.OnCancelarEliminarComida) },
            title = { Text("Eliminar comida") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                    Text("¿Seguro que quieres eliminar “${estado.nombreNuevaComida}”? Esta acción no se puede deshacer.")
                    estado.mensajeError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { emitir(ComidasEvent.OnConfirmarEliminarComida) },
                    enabled = !estado.cargando,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(if (estado.cargando) "Eliminando…" else "Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { emitir(ComidasEvent.OnCancelarEliminarComida) }, enabled = !estado.cargando) {
                    Text("Cancelar")
                }
            }
        )
    } else if (estado.mostrarFormularioAgregar) {
        DialogoAgregarComida(estado, emitir)
    }
}

@Composable
private fun DialogoAgregarComida(estado: ComidasState, emitir: (ComidasEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { emitir(ComidasEvent.OnCancelarAgregarComida) },
        title = { Text(if (estado.comidaEditandoId == null) "Agregar comida" else "Editar comida", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Espacio.sm)
            ) {
                Text("Completa el nombre y los valores nutricionales. Los macros son opcionales.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TipoComida.entries.forEach { tipo ->
                        FilterChip(
                            selected = estado.tipoNuevaComida == tipo,
                            onClick = { emitir(ComidasEvent.OnTipoNuevaComidaChange(tipo)) },
                            label = { Text(tipo.titulo) }
                        )
                    }
                }
                OutlinedTextField(
                    value = estado.nombreNuevaComida,
                    onValueChange = { emitir(ComidasEvent.OnNombreNuevaComidaChange(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombre de la comida") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = estado.kcalNuevaComida,
                    onValueChange = { emitir(ComidasEvent.OnKcalNuevaComidaChange(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Calorías (kcal) *") },
                    singleLine = true
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = estado.proteinasNuevaComida,
                        onValueChange = { emitir(ComidasEvent.OnProteinasNuevaComidaChange(it)) },
                        modifier = Modifier.width(120.dp),
                        label = { Text("Proteína g") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = estado.carbosNuevaComida,
                        onValueChange = { emitir(ComidasEvent.OnCarbosNuevaComidaChange(it)) },
                        modifier = Modifier.width(120.dp),
                        label = { Text("Carbos g") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = estado.grasasNuevaComida,
                        onValueChange = { emitir(ComidasEvent.OnGrasasNuevaComidaChange(it)) },
                        modifier = Modifier.width(120.dp),
                        label = { Text("Grasas g") },
                        singleLine = true
                    )
                }
                estado.mensajeError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = { emitir(ComidasEvent.OnGuardarComida) }, enabled = !estado.cargando) {
                Text(if (estado.cargando) "Guardando…" else if (estado.comidaEditandoId == null) "Guardar" else "Guardar cambios")
            }
        },
        dismissButton = {
            Row {
                if (estado.comidaEditandoId != null) {
                    TextButton(onClick = { emitir(ComidasEvent.OnSolicitarEliminarComida) }, enabled = !estado.cargando) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = { emitir(ComidasEvent.OnCancelarAgregarComida) }, enabled = !estado.cargando) {
                    Text("Cancelar")
                }
            }
        }
    )
}

@Composable
private fun ResumenDiario(estado: ComidasState) {
    NutriCard(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.padding(Espacio.lg), verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = UpnGold, modifier = Modifier.size(20.dp))
                Text(Formatos.FECHA_CORTA, modifier = Modifier.weight(1f).padding(start = 6.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(color = UpnGold, shape = CircleShape) {
                    Text("Meta ${estado.porcentajeMeta}%", Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = UpnDark, fontWeight = FontWeight.Bold)
                }
            }
            Text("Registro de Comidas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(Formatos.miles(estado.kcalConsumidas), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(" / ${Formatos.miles(estado.metaKcal)} kcal consumidas", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp, bottom = 4.dp))
            }
            LinearProgressIndicator(
                progress = { estado.avanceKcal },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = UpnGold,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MacroPill("Proteínas", estado.proteinasG, UpnGold, Modifier.weight(1f))
                MacroPill("Carbos", estado.carbosG, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                MacroPill("Grasas", estado.grasasG, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MacroPill(nombre: String, gramos: Int, punto: Color, modifier: Modifier = Modifier) {
    Surface(modifier, color = MaterialTheme.colorScheme.surfaceContainerLow, shape = CircleShape) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).background(punto, CircleShape))
            Spacer(Modifier.width(5.dp))
            Column {
                Text("$nombre:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Text("${gramos}g", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SelectorTipoComida(seleccionada: TipoComida, comidas: List<Comida>, onSeleccionar: (TipoComida) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TipoComida.entries.forEach { tipo ->
                val activo = tipo == seleccionada
                val kcal = comidas.filter { it.tipo == tipo && it.completada }.sumOf { it.kcal }
                Column(
                    modifier = Modifier.weight(1f).clip(MaterialTheme.shapes.medium)
                        .background(if (activo) MaterialTheme.colorScheme.inverseSurface else MaterialTheme.colorScheme.surfaceContainerLow)
                        .clickable { onSeleccionar(tipo) }.padding(vertical = 10.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (activo) Icon(Icons.Default.Check, null, tint = UpnGold, modifier = Modifier.size(14.dp))
                        Text(tipo.titulo, style = MaterialTheme.typography.labelLarge, color = if (activo) Color.White else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    }
                    Text("$kcal kcal", style = MaterialTheme.typography.labelSmall, color = if (activo) UpnGold else MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}

@Composable
private fun RegistroRapido(
    texto: String,
    cargando: Boolean,
    mensajeError: String?,
    mensajeExito: String?,
    onTextoChange: (String) -> Unit,
    onRegistrar: () -> Unit
) {
    NutriCard(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bolt, null, tint = UpnGold)
                Spacer(Modifier.width(6.dp))
                Text("Descripción rápida en texto libre", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text("Escribe en lenguaje natural lo que almorzaste en el campus y NutriUPN estimará los nutrientes automáticamente.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            Text("La estimación local es aproximada y depende de los ingredientes mencionados.", color = MaterialTheme.colorScheme.outline, style = MaterialTheme.typography.labelSmall)
            OutlinedTextField(
                value = texto,
                onValueChange = onTextoChange,
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                placeholder = { Text("ej. Menú universitario: lentejas con huevo montado, ensalada de palta y chicha morada sin azúcar...") },
                shape = MaterialTheme.shapes.medium
            )
            Button(onClick = onRegistrar, enabled = !cargando, modifier = Modifier.align(Alignment.End)) {
                Icon(Icons.Default.Bolt, null)
                Spacer(Modifier.width(6.dp))
                Text(if (cargando) "Registrando…" else "Registrar rápido")
            }
            mensajeError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            mensajeExito?.let {
                Text(it, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TimelineComidas(
    comidas: List<Comida>,
    seleccionada: TipoComida,
    cenaPendiente: Comida?,
    cenaRegistrada: Boolean,
    onEditar: (Comida) -> Unit,
    onAgregar: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.md)) {
        comidas.forEach { comida ->
            Row(verticalAlignment = Alignment.Top) {
                NodoTimeline(
                    modifier = Modifier.width(40.dp).height(132.dp),
                    comidaActiva = comida.tipo == seleccionada,
                    color = when (comida.tipo) {
                        TipoComida.DESAYUNO -> MaterialTheme.colorScheme.primary
                        TipoComida.SNACKS -> MaterialTheme.colorScheme.secondary
                        else -> UpnGold
                    }
                )
                Spacer(Modifier.width(8.dp))
                ComidaTimeline(comida, comida.tipo == seleccionada) { onEditar(comida) }
            }
        }
        if (!cenaRegistrada) {
            Row(verticalAlignment = Alignment.Top) {
                NodoPendiente(Modifier.width(40.dp).height(120.dp))
                Spacer(Modifier.width(8.dp))
                TarjetaCenaPendiente(cenaPendiente, onAgregar)
            }
        }
    }
}

@Composable
private fun NodoTimeline(modifier: Modifier, comidaActiva: Boolean, color: Color) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.TopCenter) {
        Box(Modifier.padding(top = 12.dp).width(2.dp).height(maxHeight).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = .65f)))
        Box(
            Modifier.padding(top = 4.dp).size(if (comidaActiva) 38.dp else 32.dp)
                .background(if (comidaActiva) UpnGold.copy(alpha = .22f) else MaterialTheme.colorScheme.surface, CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.surfaceContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (comidaActiva) Icon(Icons.Default.Restaurant, null, tint = UpnDark, modifier = Modifier.size(18.dp))
            else Box(Modifier.size(16.dp).background(color, CircleShape))
        }
    }
}

@Composable
private fun NodoPendiente(modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.TopCenter) {
        Box(Modifier.padding(top = 4.dp).size(32.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.MoreHoriz, null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
private fun ComidaTimeline(comida: Comida, destacada: Boolean, onEditar: () -> Unit) {
    val borde = if (destacada) UpnGold.copy(alpha = .45f) else MaterialTheme.colorScheme.surfaceContainer
    Surface(
        modifier = Modifier.fillMaxWidth().then(if (destacada) Modifier.border(1.dp, borde, MaterialTheme.shapes.large) else Modifier),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = if (destacada) 3.dp else 1.dp
    ) {
        Row {
            if (destacada) Box(Modifier.width(6.dp).fillMaxSize().background(UpnGold))
            Column(Modifier.weight(1f).padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (destacada) {
                        Surface(color = UpnGold.copy(alpha = .2f), shape = CircleShape) {
                            Text("${comida.tipo.titulo} · ${hora(comida.horaMinutos)}", Modifier.padding(horizontal = 10.dp, vertical = 4.dp), color = UpnGoldText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(hora(comida.horaMinutos), color = MaterialTheme.colorScheme.outline, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        Text("  •  ${comida.tipo.titulo}", color = UpnGoldText, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                    }
                    if (destacada) Spacer(Modifier.weight(1f))
                    Surface(color = if (destacada) UpnGold else MaterialTheme.colorScheme.surfaceContainerLow, shape = CircleShape) {
                        Text("${comida.kcal} kcal", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), fontWeight = FontWeight.Bold)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ImagenApp(comida.imagen, Modifier.size(if (destacada) 72.dp else 64.dp), descripcion = comida.nombre, iconoAlterno = Icons.Default.Restaurant)
                    Spacer(Modifier.width(Espacio.sm))
                    Column(Modifier.weight(1f)) {
                        Text(comida.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (destacada) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 4.dp)) {
                                DatoMacro("${comida.proteinasG}g proteína")
                                DatoMacro("${comida.carbosG}g carbos")
                                DatoMacro("${comida.grasasG}g grasas")
                            }
                        } else {
                            Text("${comida.proteinasG}g proteína  •  ${comida.detalle.ifBlank { "Registro del día" }}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (destacada) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✦  ${comida.detalle.ifBlank { "Alimento balanceado campus UPN" }}", modifier = Modifier.weight(1f), color = UpnGoldText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        androidx.compose.material3.TextButton(onClick = onEditar, contentPadding = PaddingValues(horizontal = 4.dp)) {
                            Text("Editar", fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.Edit, null, modifier = Modifier.padding(start = 3.dp).size(14.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DatoMacro(texto: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.small) {
        Text(texto, Modifier.padding(horizontal = 6.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

@Composable
private fun TarjetaCenaPendiente(cena: Comida?, onAgregar: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(Modifier.padding(Espacio.md), verticalArrangement = Arrangement.spacedBy(Espacio.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(hora(cena?.horaMinutos ?: 19 * 60 + 30), color = MaterialTheme.colorScheme.outline, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text("  •  Cena Programada", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                Text("Meta: ~${cena?.metaKcal?.takeIf { it > 0 } ?: 500} kcal", color = MaterialTheme.colorScheme.outline, style = MaterialTheme.typography.labelSmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Nightlight, null, tint = MaterialTheme.colorScheme.outline)
                Text("Aún no registrado", Modifier.weight(1f).padding(start = 6.dp), color = MaterialTheme.colorScheme.outline, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                androidx.compose.material3.TextButton(onClick = onAgregar, contentPadding = PaddingValues(horizontal = 10.dp)) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Text("Añadir ahora")
                }
            }
        }
    }
}

private fun hora(minutos: Int): String {
    val h24 = (minutos / 60).coerceIn(0, 23)
    val minuto = (minutos % 60).coerceIn(0, 59)
    val h12 = if (h24 % 12 == 0) 12 else h24 % 12
    return "%02d:%02d %s".format(h12, minuto, if (h24 < 12) "AM" else "PM")
}
