package com.upn.nutriupn.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.upn.nutriupn.R

val Outfit = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold),
    Font(R.font.outfit_extrabold, FontWeight.ExtraBold)
)

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
)

private fun outfit(size: Int, weight: FontWeight, line: Int, spacing: Double = 0.0) = TextStyle(
    fontFamily = Outfit, fontSize = size.sp, fontWeight = weight,
    lineHeight = line.sp, letterSpacing = spacing.em
)

private fun jakarta(size: Int, weight: FontWeight, line: Int, spacing: Double = 0.0) = TextStyle(
    fontFamily = PlusJakartaSans, fontSize = size.sp, fontWeight = weight,
    lineHeight = line.sp, letterSpacing = spacing.em
)

// Cada estilo corresponde a un token de tipografia del DESIGN.md
val Typography = Typography(
    displayLarge = outfit(44, FontWeight.ExtraBold, 52, -0.03),     // display-lg
    displayMedium = outfit(32, FontWeight.ExtraBold, 40, -0.02),    // display-lg-mobile
    displaySmall = outfit(26, FontWeight.Bold, 34, -0.01),          // headline-lg-mobile
    headlineLarge = outfit(32, FontWeight.Bold, 40, -0.02),         // headline-lg
    headlineMedium = outfit(24, FontWeight.SemiBold, 32, -0.01),    // headline-md
    headlineSmall = outfit(20, FontWeight.SemiBold, 28),            // headline-sm
    titleLarge = outfit(26, FontWeight.Bold, 34, -0.01),            // headline-lg-mobile
    titleMedium = jakarta(18, FontWeight.SemiBold, 26),             // title-md
    titleSmall = jakarta(14, FontWeight.Bold, 20, 0.01),            // label-lg
    bodyLarge = jakarta(16, FontWeight.Normal, 24),                 // body-lg
    bodyMedium = jakarta(14, FontWeight.Normal, 22),                // body-md
    bodySmall = jakarta(12, FontWeight.Normal, 18),                 // body-sm
    labelLarge = jakarta(14, FontWeight.Bold, 20, 0.01),            // label-lg
    labelMedium = jakarta(12, FontWeight.SemiBold, 16, 0.02),       // label-md
    labelSmall = jakarta(11, FontWeight.SemiBold, 14, 0.04)         // label-sm
)
