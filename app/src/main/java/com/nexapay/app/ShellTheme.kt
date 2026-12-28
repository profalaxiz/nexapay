package com.nexapay.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val NexaColors = lightColorScheme(
    primary = Color(0xFF2854D4),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E9FF),
    onPrimaryContainer = Color(0xFF102B84),
    secondary = Color(0xFF286857),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD5F7E5),
    onSecondaryContainer = Color(0xFF153D30),
    tertiary = Color(0xFF8A5034),
    tertiaryContainer = Color(0xFFFFE1CD),
    onTertiaryContainer = Color(0xFF67381F),
    background = Color(0xFFF5F7FC),
    onBackground = Color(0xFF15223A),
    surface = Color.White,
    onSurface = Color(0xFF15223A),
    surfaceVariant = Color(0xFFECF0F7),
    onSurfaceVariant = Color(0xFF607088),
    outline = Color(0xFFB6C1D1),
    outlineVariant = Color(0xFFDDE4F0),
    error = Color(0xFFBA3141),
    errorContainer = Color(0xFFFFDAD9),
    onErrorContainer = Color(0xFF641722)
)

private val NexaTypography = Typography(
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 32.sp, letterSpacing = (-0.9).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = (-0.65).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 23.sp, letterSpacing = (-0.45).sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 10.sp)
)

@Composable
fun NexaPayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NexaColors, typography = NexaTypography, content = content)
}
