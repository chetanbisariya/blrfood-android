package com.blrfood.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class BlrFoodPalette(
    val isDark: Boolean,
    val bgBody: Color,
    val bgSurface: Color,
    val bgSurfaceAlt: Color,
    val bgSubtle: Color,
    val bgInput: Color,
    val textMain: Color,
    val textBody: Color,
    val textMuted: Color,
    val borderLight: Color,
    val borderCard: Color,
    val terracotta: Color,
    val terracottaSoft: Color,
    val amber: Color,
    val amberSoft: Color,
    val vegBg: Color,
    val vegText: Color,
    val vegBorder: Color,
    val barBg: Color,
    val barText: Color,
    val barBorder: Color,
    val openBg: Color,
    val openText: Color,
    val closedBg: Color,
    val closedText: Color,
    val pressBg: Color,
    val pressText: Color,
    val pressBorder: Color,
    val ratingBg: Color,
    val ratingText: Color
)

val LightBlrPalette = BlrFoodPalette(
    isDark = false,
    bgBody = Color(0xFFFAF6F0),
    bgSurface = Color(0xFFFFFFFF),
    bgSurfaceAlt = Color(0xFFF3ECE1),
    bgSubtle = Color(0xFFF7F1E7),
    bgInput = Color(0xFFFFFFFF),
    textMain = Color(0xFF1A1614),
    textBody = Color(0xFF2F2925),
    textMuted = Color(0xFF5A524B),
    borderLight = Color(0xFFE9E0D4),
    borderCard = Color(0xFFDFD4C5),
    terracotta = Color(0xFFC24414),
    terracottaSoft = Color(0xFFFCEEE8),
    amber = Color(0xFFD97706),
    amberSoft = Color(0xFFFEF3C7),
    vegBg = Color(0xFFE8F9F1),
    vegText = Color(0xFF064E3B),
    vegBorder = Color(0xFF6EE7B7),
    barBg = Color(0xFFF3F0FF),
    barText = Color(0xFF4C1D95),
    barBorder = Color(0xFFDDD6FE),
    openBg = Color(0xFFDCFCE7),
    openText = Color(0xFF14532D),
    closedBg = Color(0xFFFEE2E2),
    closedText = Color(0xFF991B1B),
    pressBg = Color(0xFFFFFBEB),
    pressText = Color(0xFF78350F),
    pressBorder = Color(0xFFFDE68A),
    ratingBg = Color(0xFFFEF3C7),
    ratingText = Color(0xFF7C3508)
)

val DarkBlrPalette = BlrFoodPalette(
    isDark = true,
    bgBody = Color(0xFF12100E),
    bgSurface = Color(0xFF1C1917),
    bgSurfaceAlt = Color(0xFF2C2724),
    bgSubtle = Color(0xFF231F1C),
    bgInput = Color(0xFF26221F),
    textMain = Color(0xFFFAF5EE),
    textBody = Color(0xFFE7E0D8),
    textMuted = Color(0xFFB8AFA4),
    borderLight = Color(0xFF302A25),
    borderCard = Color(0xFF3E3730),
    terracotta = Color(0xFFFF7847),
    terracottaSoft = Color(0xFF331B11),
    amber = Color(0xFFFBBF24),
    amberSoft = Color(0xFF2D230E),
    vegBg = Color(0xFF073B2D),
    vegText = Color(0xFF86EFAC),
    vegBorder = Color(0xFF059669),
    barBg = Color(0xFF2B135C),
    barText = Color(0xFFE9D5FF),
    barBorder = Color(0xFF6D28D9),
    openBg = Color(0xFF073B2D),
    openText = Color(0xFF86EFAC),
    closedBg = Color(0xFF5F1515),
    closedText = Color(0xFFFCA5A5),
    pressBg = Color(0xFF261F11),
    pressText = Color(0xFFFDE68A),
    pressBorder = Color(0xFF78350F),
    ratingBg = Color(0xFF2D230E),
    ratingText = Color(0xFFFCD34D)
)

val LocalBlrPalette = staticCompositionLocalOf { LightBlrPalette }

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFC24414),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCEEE8),
    onPrimaryContainer = Color(0xFF6B2006),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = Color(0xFFFAF6F0),
    onBackground = Color(0xFF1A1614),
    surface = Color(0xFFFAF6F0),
    onSurface = Color(0xFF1A1614),
    surfaceVariant = Color(0xFFF3ECE1),
    onSurfaceVariant = Color(0xFF5A524B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F1E7),
    surfaceContainer = Color(0xFFF3ECE1),
    surfaceContainerHigh = Color(0xFFECE3D6),
    surfaceContainerHighest = Color(0xFFE5DACB),
    outline = Color(0xFFDFD4C5),
    outlineVariant = Color(0xFFE9E0D4)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF7847),
    onPrimary = Color(0xFF1A1614),
    primaryContainer = Color(0xFF331B11),
    onPrimaryContainer = Color(0xFFFFC1AA),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF1A1614),
    secondaryContainer = Color(0xFF2D230E),
    onSecondaryContainer = Color(0xFFFDE68A),
    background = Color(0xFF12100E),
    onBackground = Color(0xFFFAF5EE),
    surface = Color(0xFF12100E),
    onSurface = Color(0xFFFAF5EE),
    surfaceVariant = Color(0xFF2C2724),
    onSurfaceVariant = Color(0xFFB8AFA4),
    surfaceContainerLowest = Color(0xFF171412),
    surfaceContainerLow = Color(0xFF1C1917),
    surfaceContainer = Color(0xFF231F1C),
    surfaceContainerHigh = Color(0xFF2C2724),
    surfaceContainerHighest = Color(0xFF36302C),
    outline = Color(0xFF3E3730),
    outlineVariant = Color(0xFF302A25)
)

private val BlrShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val BlrTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 31.sp,
        lineHeight = 37.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun BlrFoodTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkBlrPalette else LightBlrPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalBlrPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BlrTypography,
            shapes = BlrShapes,
            content = content
        )
    }
}
