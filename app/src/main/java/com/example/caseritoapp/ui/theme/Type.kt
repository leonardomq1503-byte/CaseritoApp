package com.example.caseritoapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.caseritoapp.R

private val jakarta = FontFamily(
    Font(R.font.plus_jakarta_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_extrabold, FontWeight.ExtraBold)
)

private fun estilo(size: Int, height: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = jakarta, fontSize = size.sp, lineHeight = height.sp,
    fontWeight = weight, letterSpacing = tracking.sp
)

val CaseritoTypography = Typography(
    displayLarge = estilo(32, 40, FontWeight.ExtraBold, -0.64),
    displayMedium = estilo(30, 38, FontWeight.ExtraBold, -0.6),
    displaySmall = estilo(28, 36, FontWeight.Bold, -0.5),
    headlineLarge = estilo(24, 32, FontWeight.Bold, -0.36),
    headlineMedium = estilo(20, 28, FontWeight.Bold, -0.2),
    headlineSmall = estilo(18, 24, FontWeight.SemiBold),
    titleLarge = estilo(24, 32, FontWeight.Bold, -0.36),
    titleMedium = estilo(16, 22, FontWeight.SemiBold),
    titleSmall = estilo(14, 20, FontWeight.SemiBold),
    bodyLarge = estilo(16, 24, FontWeight.Normal),
    bodyMedium = estilo(14, 20, FontWeight.Normal),
    bodySmall = estilo(13, 18, FontWeight.Normal),
    labelLarge = estilo(14, 18, FontWeight.SemiBold, 0.14),
    labelMedium = estilo(12, 16, FontWeight.SemiBold, 0.24),
    labelSmall = estilo(11, 14, FontWeight.Bold, 0.44)
)
