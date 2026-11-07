package com.upn.nutriupn.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upn.nutriupn.R
import com.upn.nutriupn.ui.theme.BordeTarjeta
import com.upn.nutriupn.ui.theme.Espacio
import com.upn.nutriupn.ui.theme.UpnGold

/** Tarjeta nivel 1 del DESIGN.md: superficie blanca, borde fino y sombra sutil. */
@Composable
fun NutriCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    borde: Color = BordeTarjeta,
    elevacion: Dp = 1.dp,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        border = BorderStroke(1.dp, borde),
        shadowElevation = elevacion
    ) {
        Column(content = contenido)
    }
}

/** Etiqueta tipo pildora para ODS 3, kcal, estados, etc. */
@Composable
fun Pildora(
    texto: String,
    fondo: Color,
    color: Color,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    borde: Color? = null,
    estilo: TextStyle = MaterialTheme.typography.labelSmall,
    forma: Shape = CircleShape
) {
    Row(
        modifier = modifier
            .clip(forma)
            .background(fondo)
            .then(if (borde != null) Modifier.border(1.dp, borde, forma) else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            Icon(icono, null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(texto, color = color, style = estilo)
    }
}

@Composable
fun PuntoColor(color: Color, tamano: Dp = 8.dp) {
    Box(Modifier.size(tamano).background(color, CircleShape))
}

/** Icono dentro de un contenedor redondeado. */
@Composable
fun IconoCaja(
    icono: ImageVector,
    fondo: Color,
    tinte: Color,
    tamano: Dp = 40.dp,
    tamanoIcono: Dp = 20.dp,
    forma: Shape = MaterialTheme.shapes.medium
) {
    Box(
        modifier = Modifier.size(tamano).clip(forma).background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, null, tint = tinte, modifier = Modifier.size(tamanoIcono))
    }
}

/** Foto de drawable por nombre; muestra un icono si el nombre no tiene imagen. */
@Composable
fun ImagenApp(
    nombre: String?,
    modifier: Modifier = Modifier,
    forma: Shape = MaterialTheme.shapes.small,
    descripcion: String? = null,
    iconoAlterno: ImageVector = Icons.Filled.Person
) {
    val recurso = imagenPorNombre(nombre)
    Box(
        modifier = modifier.clip(forma).background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        if (recurso != null) {
            Image(
                painter = painterResource(recurso),
                contentDescription = descripcion,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(iconoAlterno, descripcion, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Avatar del encabezado: foto con aro dorado, o icono de persona si no hay foto. */
@Composable
fun AvatarUsuario(avatar: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(44.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (imagenPorNombre(avatar) != null) {
            ImagenApp(
                nombre = avatar,
                forma = CircleShape,
                descripcion = "Perfil",
                modifier = Modifier.size(32.dp).border(2.dp, UpnGold, CircleShape)
            )
        } else {
            Box(
                modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Person, "Perfil",
                    tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun CampanaNotificaciones(onClick: () -> Unit, conPunto: Boolean = false) {
    IconButton(onClick = onClick) {
        Box {
            Icon(
                Icons.Filled.Notifications, "Recordatorios y notificaciones",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (conPunto) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(10.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .padding(2.dp).background(UpnGold, CircleShape)
                )
            }
        }
    }
}

/** Encabezado comun: logo, titulo y acciones (con flecha de regreso en pantallas de pila). */
@Composable
fun NutriTopBar(
    titulo: String,
    modifier: Modifier = Modifier,
    supertitulo: String? = null,
    onAtras: (() -> Unit)? = null,
    acciones: @Composable () -> Unit = {}
) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().height(64.dp)
                .padding(start = if (onAtras != null) Espacio.xs else Espacio.margen, end = Espacio.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onAtras != null) {
                IconButton(onClick = onAtras) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
            Image(
                painter = painterResource(R.drawable.ic_logo_nutriupn),
                contentDescription = "Logo NutriUPN",
                contentScale = ContentScale.Fit,
                modifier = Modifier.width(96.dp).height(24.dp)
            )
            Spacer(Modifier.width(Espacio.sm))
            Column(Modifier.weight(1f)) {
                if (supertitulo != null) {
                    Text(
                        supertitulo.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Text(
                    titulo,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            acciones()
        }
    }
}

/** Halo decorativo (equivale a los circulos con blur de los code.html). */
@Composable
fun HaloDecorativo(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier.background(
            Brush.radialGradient(listOf(color, Color.Transparent))
        )
    )
}
