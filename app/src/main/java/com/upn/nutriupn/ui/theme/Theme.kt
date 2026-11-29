package com.upn.nutriupn.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NutriColorScheme = lightColorScheme(
    primary = MdPrimary,
    onPrimary = MdOnPrimary,
    primaryContainer = MdPrimaryContainer,
    onPrimaryContainer = MdOnPrimaryContainer,
    inversePrimary = MdInversePrimary,
    secondary = MdSecondary,
    onSecondary = MdOnSecondary,
    secondaryContainer = MdSecondaryContainer,
    onSecondaryContainer = MdOnSecondaryContainer,
    tertiary = MdTertiary,
    onTertiary = MdOnTertiary,
    tertiaryContainer = MdTertiaryContainer,
    onTertiaryContainer = MdOnTertiaryContainer,
    background = MdBackground,
    onBackground = MdOnBackground,
    surface = MdSurface,
    onSurface = MdOnSurface,
    surfaceVariant = MdSurfaceVariant,
    onSurfaceVariant = MdOnSurfaceVariant,
    surfaceTint = MdSurfaceTint,
    inverseSurface = MdInverseSurface,
    inverseOnSurface = MdInverseOnSurface,
    error = MdError,
    onError = MdOnError,
    errorContainer = MdErrorContainer,
    onErrorContainer = MdOnErrorContainer,
    outline = MdOutline,
    outlineVariant = MdOutlineVariant,
    surfaceBright = MdSurfaceBright,
    surfaceDim = MdSurfaceDim,
    surfaceContainerLowest = MdSurfaceContainerLowest,
    surfaceContainerLow = MdSurfaceContainerLow,
    surfaceContainer = MdSurfaceContainer,
    surfaceContainerHigh = MdSurfaceContainerHigh,
    surfaceContainerHighest = MdSurfaceContainerHighest
)

// rounded del DESIGN.md: sm 4, DEFAULT 8, md 12, lg 16, xl 24
private val NutriShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

// spacing del DESIGN.md
object Espacio {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 40.dp
    val margen = 16.dp
}

// El DESIGN.md solo define tema claro, por eso no hay esquema oscuro ni color dinamico.
@Composable
fun NutriUPNTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NutriColorScheme,
        typography = Typography,
        shapes = NutriShapes,
        content = content
    )
}
