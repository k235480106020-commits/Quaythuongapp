package com.phanvanhai.luckywheel.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PurplePrimary = Color(0xFF5B21B6)
val PurpleLight = Color(0xFF7C3AED)
val PurpleSoft = Color(0xFFEDE9FE)
val OrangeAccent = Color(0xFFEA580C)
val AmberGold = Color(0xFFF59E0B)
val BlueAccent = Color(0xFF0284C7)
val EmeraldAccent = Color(0xFF059669)
val FuchsiaAccent = Color(0xFFC026D3)
val IndigoAccent = Color(0xFF4338CA)
val RoseAccent = Color(0xFFE11D48)

val CanvasBgTop = Color(0xFFF6F3FF)
val CanvasBgBottom = Color(0xFFFFF6EE)
val CardSurface = Color(0xFFFFFFFF)
val BorderHairline = Color(0xFFE7E2F3)
val TextPrimary = Color(0xFF1E1B4B)
val TextSecondary = Color(0xFF5B5675)

val WheelSlicePalette = listOf(
    PurpleLight,
    AmberGold,
    BlueAccent,
    OrangeAccent,
    EmeraldAccent,
    FuchsiaAccent,
    IndigoAccent,
    RoseAccent
)

private val LuckyWheelColorScheme = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    primaryContainer = PurpleSoft,
    onPrimaryContainer = PurplePrimary,
    secondary = OrangeAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEDD5),
    onSecondaryContainer = Color(0xFF9A3412),
    tertiary = BlueAccent,
    onTertiary = Color.White,
    background = CanvasBgTop,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1EDF9),
    onSurfaceVariant = TextSecondary,
    outline = BorderHairline,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val LuckyWheelTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        color = TextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun LuckyWheelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuckyWheelColorScheme,
        typography = LuckyWheelTypography,
        content = content
    )
}
