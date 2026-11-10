package com.example.counter.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.sp

private val BaseTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 72.sp,
        lineHeight = 80.sp,
        letterSpacing = (-1).sp
    )
)

/** Çok satırlı yazılarda satırlar dengeli bölünsün: tek kelime alt satırda yalnız kalmasın. */
private fun TextStyle.balanced() = copy(lineBreak = LineBreak.Paragraph)

val Typography = BaseTypography.copy(
    displayLarge = BaseTypography.displayLarge.balanced(),
    displayMedium = BaseTypography.displayMedium.balanced(),
    displaySmall = BaseTypography.displaySmall.balanced(),
    headlineLarge = BaseTypography.headlineLarge.balanced(),
    headlineMedium = BaseTypography.headlineMedium.balanced(),
    headlineSmall = BaseTypography.headlineSmall.balanced(),
    titleLarge = BaseTypography.titleLarge.balanced(),
    titleMedium = BaseTypography.titleMedium.balanced(),
    titleSmall = BaseTypography.titleSmall.balanced(),
    bodyLarge = BaseTypography.bodyLarge.balanced(),
    bodyMedium = BaseTypography.bodyMedium.balanced(),
    bodySmall = BaseTypography.bodySmall.balanced(),
    labelLarge = BaseTypography.labelLarge.balanced(),
    labelMedium = BaseTypography.labelMedium.balanced(),
    labelSmall = BaseTypography.labelSmall.balanced()
)
