package com.upn.nutriupn.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upn.nutriupn.ui.theme.BordeTarjeta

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
