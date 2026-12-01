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

val Typography = Typography(
    displayLarge = outfit(44, FontWeight.ExtraBold, 52, -0.03),
    displayMedium = outfit(32, FontWeight.ExtraBold, 40, -0.02),
    displaySmall = outfit(26, FontWeight.Bold, 34, -0.01),
    headlineLarge = outfit(32, FontWeight.Bold, 40, -0.02),
    headlineMedium = outfit(24, FontWeight.SemiBold, 32, -0.01),
    headlineSmall = outfit(20, FontWeight.SemiBold, 28),
    titleLarge = outfit(26, FontWeight.Bold, 34, -0.01),
    titleMedium = jakarta(18, FontWeight.SemiBold, 26),
    titleSmall = jakarta(14, FontWeight.Bold, 20, 0.01),
    bodyLarge = jakarta(16, FontWeight.Normal, 24),
    bodyMedium = jakarta(14, FontWeight.Normal, 22),
    bodySmall = jakarta(12, FontWeight.Normal, 18),
    labelLarge = jakarta(14, FontWeight.Bold, 20, 0.01),
    labelMedium = jakarta(12, FontWeight.SemiBold, 16, 0.02),
    labelSmall = jakarta(11, FontWeight.SemiBold, 14, 0.04)
)
