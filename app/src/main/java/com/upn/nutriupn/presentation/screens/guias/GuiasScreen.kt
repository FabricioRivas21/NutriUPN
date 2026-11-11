
package com.upn.nutriupn.presentation.screens.guias

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upn.nutriupn.R
import com.upn.nutriupn.presentation.common.AvatarUsuario
import com.upn.nutriupn.presentation.common.CampanaNotificaciones
import com.upn.nutriupn.presentation.common.NutriTopBar
import com.upn.nutriupn.ui.theme.BordeTarjeta
import com.upn.nutriupn.ui.theme.MdOnSurfaceVariant
import com.upn.nutriupn.ui.theme.MdSurface
import com.upn.nutriupn.ui.theme.MdSurfaceContainer
import com.upn.nutriupn.ui.theme.MdSurfaceContainerLowest
import com.upn.nutriupn.ui.theme.MdTertiary
import com.upn.nutriupn.ui.theme.MdTertiaryContainer
import com.upn.nutriupn.ui.theme.UpnBlack
import com.upn.nutriupn.ui.theme.UpnGold
import com.upn.nutriupn.ui.theme.UpnGoldText

// Alias a los colores del tema (ui/theme/Color.kt), para que la pantalla siga el diseno comun
private val Amarillo = UpnGold
private val Verde = MdTertiary
private val Turquesa = MdTertiaryContainer
private val Fondo = MdSurface
private val GrisTexto = MdOnSurfaceVariant
private val Negro = UpnBlack
private val Blanco = MdSurfaceContainerLowest
private val DoradoTexto = UpnGoldText

private data class GuiaNutricional(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val minutos: Int,
    val imagen: Int,
    val etiqueta: String
)

private val guiasNutriUPN = listOf(
    GuiaNutricional(
        id = 1,
        titulo = "Guía de supervivencia nutricional en semana de parciales",
        descripcion = "Estrategias accesibles y económicas para mantenerte alerta y concentrado durante tus exámenes.",
        categoria = "Alimentación",
        minutos = 4,
        imagen = R.drawable.guia_campus,
        etiqueta = "Consejos Bienestar UPN"
    ),
    GuiaNutricional(
        id = 2,
        titulo = "5 snacks energéticos para estudiantes",
        descripcion = "Alternativas saludables, económicas y fáciles de preparar para llevar a la universidad.",
        categoria = "Snacks saludables",
        minutos = 3,
        imagen = R.drawable.guia_snacks,
        etiqueta = "Bajo presupuesto"
    ),
    GuiaNutricional(
        id = 3,
        titulo = "El plato inteligente del universitario",
        descripcion = "Aprende a combinar proteínas, cereales y verduras para una alimentación equilibrada.",
        categoria = "Alimentación",
        minutos = 5,
        imagen = R.drawable.guia_plato,
        etiqueta = "Nutrición Campus"
    ),
    GuiaNutricional(
        id = 4,
        titulo = "Mitos de las bebidas energizantes en amanecidas de estudio",
        descripcion = "Descubre por qué el exceso de azúcar y cafeína no sustituye al descanso.",
        categoria = "Artículos",
        minutos = 2,
        imagen = R.drawable.guia_energizantes,
        etiqueta = "Salud Cognitiva"
    ),
    GuiaNutricional(
        id = 5,
        titulo = "Cómo mantenerte hidratado en clases de 3 horas continuas",
        descripcion = "Técnicas sencillas para mantener una hidratación adecuada durante tu jornada universitaria.",
        categoria = "Hidratación",
        minutos = 3,
        imagen = R.drawable.guia_hidratacion,
        etiqueta = "Bienestar Diario"
    )
)

@Composable
fun GuiasScreen(
    viewModel: GuiasViewModel,
    onIrPerfil: () -> Unit,
    onIrRecordatorios: () -> Unit
) {
    val estado by viewModel.estados.collectAsState()
    val busqueda = estado.busqueda
    val categoria = estado.categoria
    val soloFavoritos = estado.soloFavoritos
    val favoritos = estado.favoritos
    val guiaAbierta = estado.guiaAbiertaId?.let { id -> guiasNutriUPN.firstOrNull { it.id == id } }

    fun cambiarFavorito(id: Int) = viewModel.alternarFavorito(id)

    val categorias = listOf(
        "Todos",
        "Snacks saludables",
        "Alimentación",
        "Hidratación",
        "Artículos"
    )

    val resultados = guiasNutriUPN.filter { guia ->
        val coincideBusqueda =
            busqueda.isBlank() ||
                    guia.titulo.contains(busqueda, ignoreCase = true) ||
                    guia.descripcion.contains(busqueda, ignoreCase = true) ||
                    guia.etiqueta.contains(busqueda, ignoreCase = true)

        val coincideCategoria =
            categoria == "Todos" || guia.categoria == categoria

        val coincideFavoritos =
            !soloFavoritos || favoritos.contains(guia.id)

        coincideBusqueda && coincideCategoria && coincideFavoritos
    }

    val seleccionada = guiaAbierta

    if (seleccionada != null) {
        PantallaLecturaGuia(
            guia = seleccionada,
            esFavorito = favoritos.contains(seleccionada.id),
            onVolver = { viewModel.onAbrirGuia(null) },
            onFavorito = { cambiarFavorito(seleccionada.id) }
        )
        return
    }

    Column(Modifier.fillMaxSize().background(Fondo)) {
        NutriTopBar(
            titulo = "Guías nutricionales",
            supertitulo = "NutriUPN",
            acciones = {
                CampanaNotificaciones(onIrRecordatorios)
                AvatarUsuario(estado.usuario?.avatar, onIrPerfil)
            }
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // BUSCADOR
            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = viewModel::onBusqueda,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Buscar temas, recetas o consejos",
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = GrisTexto
                        )
                    },
                    trailingIcon = {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filtros",
                            tint = Amarillo,
                            modifier = Modifier.clickable { viewModel.onLimpiarFiltros() }
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Blanco,
                        unfocusedContainerColor = Blanco,
                        focusedBorderColor = Amarillo,
                        unfocusedBorderColor = BordeTarjeta
                    )
                )
            }

            // CATEGORÍAS
            item {
                Row(
                    modifier = Modifier.horizontalScroll(
                        rememberScrollState()
                    ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categorias.forEach { opcion ->
                        FilterChip(
                            selected = categoria == opcion,
                            onClick = { viewModel.onCategoria(opcion) },
                            label = {
                                Text(
                                    opcion,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Amarillo,
                                selectedLabelColor = Negro
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }
            }

            // RECOMENDADO PARA EL CAMPUS
            if (resultados.any { it.id == 1 }) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "● Recomendado para el Campus",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Negro,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            "SEMANA 12\nUPN",
                            fontSize = 10.sp,
                            color = DoradoTexto,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item {
                    val destacada = guiasNutriUPN.first()

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Blanco
                        ),
                        elevation = CardDefaults.cardElevation(3.dp)
                    ) {
                        Column {
                            Box {
                                Image(
                                    painter = painterResource(
                                        destacada.imagen
                                    ),
                                    contentDescription = destacada.titulo,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp),
                                    contentScale = ContentScale.Crop
                                )

                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp),
                                    color = Turquesa,
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        "ODS 3 Salud",
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 5.dp
                                        ),
                                        fontSize = 11.sp,
                                        color = Verde,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                BotonFavorito(
                                    esFavorito = favoritos.contains(1),
                                    onClick = { cambiarFavorito(1) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.AccessTime,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = DoradoTexto
                                    )

                                    Spacer(Modifier.width(5.dp))

                                    Text(
                                        "4 min de lectura",
                                        fontSize = 12.sp,
                                        color = GrisTexto
                                    )

                                    Text(
                                        "  •  Bienestar UPN",
                                        fontSize = 12.sp,
                                        color = Verde
                                    )
                                }

                                Text(
                                    destacada.titulo,
                                    fontSize = 20.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Negro
                                )

                                Text(
                                    destacada.descripcion,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    color = GrisTexto,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Button(
                                    onClick = {
                                        viewModel.onAbrirGuia(destacada.id)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Amarillo,
                                        contentColor = Negro
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        "Leer guía completa",
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // MIS FAVORITOS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Amarillo
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        "Mis Favoritos",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        if (soloFavoritos)
                            "Ver todos"
                        else
                            "${favoritos.size} guardados",
                        fontSize = 12.sp,
                        color = Verde,
                        modifier = Modifier.clickable {
                            viewModel.onAlternarSoloFavoritos()
                        }
                    )
                }
            }

            val favoritosVisibles = resultados.filter {
                it.id != 1 && favoritos.contains(it.id)
            }

            if (favoritosVisibles.isEmpty()) {
                item {
                    Text(
                        "No hay favoritos en esta categoría.",
                        fontSize = 13.sp,
                        color = GrisTexto
                    )
                }
            } else {
                items(
                    items = favoritosVisibles,
                    key = { "favorito_${it.id}" }
                ) { guia ->
                    TarjetaFavorita(
                        guia = guia,
                        onAbrir = { viewModel.onAbrirGuia(guia.id) },
                        onFavorito = { cambiarFavorito(guia.id) }
                    )
                }
            }

            // ARTÍCULOS E INFOGRAFÍAS
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = Verde
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        "Artículos e Infografías",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        "Ver catálogo",
                        fontSize = 12.sp,
                        color = DoradoTexto,
                        modifier = Modifier.clickable { viewModel.onLimpiarFiltros() }
                    )
                }
            }

            val articulos = resultados.filter {
                it.id != 1 && it !in favoritosVisibles
            }

            items(
                items = articulos,
                key = { "articulo_${it.id}" }
            ) { guia ->
                TarjetaArticulo(
                    guia = guia,
                    esFavorito = favoritos.contains(guia.id),
                    onAbrir = { viewModel.onAbrirGuia(guia.id) },
                    onFavorito = { cambiarFavorito(guia.id) }
                )
            }

            if (resultados.isEmpty()) {
                item {
                    Text(
                        "No se encontraron guías con esos filtros.",
                        color = GrisTexto
                    )
                }
            }

            // CONSULTAS
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MdSurfaceContainer
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Amarillo,
                            shape = CircleShape
                        ) {
                            Icon(
                                Icons.Default.LocalDining,
                                contentDescription = null,
                                modifier = Modifier.padding(12.dp),
                                tint = Negro
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "¿Tienes dudas?",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Consulta con un profesional de nutrición",
                                fontSize = 12.sp,
                                color = GrisTexto
                            )
                        }

                        Text(
                            "Próximamente",
                            fontSize = 11.sp,
                            color = Verde
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BotonFavorito(
    esFavorito: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Blanco,
        shadowElevation = 3.dp
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = if (esFavorito)
                    Icons.Default.Favorite
                else
                    Icons.Default.FavoriteBorder,
                contentDescription = if (esFavorito)
                    "Quitar de favoritos"
                else
                    "Agregar a favoritos",
                tint = Amarillo
            )
        }
    }
}

@Composable
private fun TarjetaFavorita(
    guia: GuiaNutricional,
    onAbrir: () -> Unit,
    onFavorito: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAbrir),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(guia.imagen),
                contentDescription = guia.titulo,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    guia.categoria.uppercase(),
                    fontSize = 10.sp,
                    color = Verde,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    guia.titulo,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = GrisTexto
                    )

                    Spacer(Modifier.width(4.dp))

                    Text(
                        "${guia.minutos} min de lectura",
                        fontSize = 11.sp,
                        color = GrisTexto
                    )
                }
            }

            IconButton(onClick = onFavorito) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = "Quitar favorito",
                    tint = Amarillo
                )
            }
        }
    }
}

@Composable
private fun TarjetaArticulo(
    guia: GuiaNutricional,
    esFavorito: Boolean,
    onAbrir: () -> Unit,
    onFavorito: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Box {
                Image(
                    painter = painterResource(guia.imagen),
                    contentDescription = guia.titulo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clickable(onClick = onAbrir),
                    contentScale = ContentScale.Crop
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    color = Negro.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        guia.categoria,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 5.dp
                        ),
                        color = Blanco,
                        fontSize = 11.sp
                    )
                }

                BotonFavorito(
                    esFavorito = esFavorito,
                    onClick = onFavorito,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                )
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = DoradoTexto,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(
                        "${guia.minutos} min de lectura",
                        fontSize = 12.sp,
                        color = DoradoTexto
                    )

                    Text(
                        "  •  ${guia.etiqueta}",
                        fontSize = 12.sp,
                        color = Verde
                    )
                }

                Text(
                    guia.titulo,
                    fontSize = 19.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onAbrir)
                )

                Text(
                    guia.descripcion,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = GrisTexto,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Validado por Nutrición UPN",
                        color = Verde,
                        fontSize = 11.sp
                    )

                    TextButton(onClick = onAbrir) {
                        Text("Leer →", color = Verde)
                    }
                }
            }
        }
    }
}

@Composable
private fun PantallaLecturaGuia(
    guia: GuiaNutricional,
    esFavorito: Boolean,
    onVolver: () -> Unit,
    onFavorito: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onVolver) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver"
                    )
                }

                Text(
                    "Guía NutriUPN",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.weight(1f))

                IconButton(onClick = onFavorito) {
                    Icon(
                        if (esFavorito)
                            Icons.Default.Favorite
                        else
                            Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = Amarillo
                    )
                }
            }
        }

        item {
            Image(
                painter = painterResource(guia.imagen),
                contentDescription = guia.titulo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop
            )
        }

        item {
            Text(
                guia.categoria.uppercase(),
                color = Verde,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                guia.titulo,
                fontSize = 25.sp,
                lineHeight = 31.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "${guia.minutos} min de lectura",
                fontSize = 13.sp,
                color = GrisTexto
            )

            Spacer(Modifier.height(20.dp))

            Text(
                guia.descripcion,
                fontSize = 17.sp,
                lineHeight = 26.sp
            )

            Spacer(Modifier.height(20.dp))

            Text(
                "Contenido completo en preparación.",
                fontSize = 15.sp,
                color = GrisTexto
            )
        }

        item {
            Button(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Amarillo,
                    contentColor = Negro
                )
            ) {
                Text("Volver a todas las guías")
            }
        }
    }
}
