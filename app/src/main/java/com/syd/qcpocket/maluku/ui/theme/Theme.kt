package com.syd.qcpocket.maluku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object NotionColors {
    val BrandNavy = Color(0xFF10172A)
    val BrandNavyMid = Color(0xFF1E293B)
    val PrimaryPurple = Color(0xFF6C47FF)
    val PrimaryPurplePressed = Color(0xFF5632E0)
    val LinkBlue = Color(0xFF0A66C2)

    val CanvasLight = Color(0xFFFFFFFF)
    val SurfaceLight = Color(0xFFF7F7F5)
    val HairlineLight = Color(0xFFE6E6E3)
    val InkLight = Color(0xFF1A1A1A)
    val CharcoalLight = Color(0xFF37352F)
    val SlateLight = Color(0xFF6B6B66)

    val CanvasDark = Color(0xFF191919)
    val SurfaceDark = Color(0xFF232323)
    val HairlineDark = Color(0xFF323232)
    val InkDark = Color(0xFFEDEDEC)
    val CharcoalDark = Color(0xFFD4D4D0)
    val SlateDark = Color(0xFF9B9A95)

    // Pastel Feature Card Tints
    val TintPeach = Color(0xFFFFF1E6)
    val TintRose = Color(0xFFFDEEF2)
    val TintMint = Color(0xFFECFDF3)
    val TintLavender = Color(0xFFF3EEFF)
    val TintSky = Color(0xFFEEF6FF)
    val TintYellow = Color(0xFFFEF9C3)
    val TintYellowBold = Color(0xFFFDE047)

    // Dark-adapted subtle container tints
    val TintPeachDark = Color(0xFF3A291F)
    val TintRoseDark = Color(0xFF3A242B)
    val TintMintDark = Color(0xFF1B3327)
    val TintLavenderDark = Color(0xFF2B2440)
    val TintSkyDark = Color(0xFF1D2D40)
    val TintYellowDark = Color(0xFF383219)

    val Success = Color(0xFF166534)
    val Warning = Color(0xFF9A3412)
    val Error = Color(0xFF9B1C1C)
}

data class NotionExtendedColors(
    val isDark: Boolean,
    val hairline: Color,
    val charcoal: Color,
    val slate: Color,
    val peach: Color,
    val rose: Color,
    val mint: Color,
    val lavender: Color,
    val sky: Color,
    val yellow: Color,
    val yellowBold: Color,
    val heroBg: Color
)

private val LightExtended = NotionExtendedColors(
    isDark = false,
    hairline = NotionColors.HairlineLight,
    charcoal = NotionColors.CharcoalLight,
    slate = NotionColors.SlateLight,
    peach = NotionColors.TintPeach,
    rose = NotionColors.TintRose,
    mint = NotionColors.TintMint,
    lavender = NotionColors.TintLavender,
    sky = NotionColors.TintSky,
    yellow = NotionColors.TintYellow,
    yellowBold = NotionColors.TintYellowBold,
    heroBg = NotionColors.BrandNavy
)

private val DarkExtended = NotionExtendedColors(
    isDark = true,
    hairline = NotionColors.HairlineDark,
    charcoal = NotionColors.CharcoalDark,
    slate = NotionColors.SlateDark,
    peach = NotionColors.TintPeachDark,
    rose = NotionColors.TintRoseDark,
    mint = NotionColors.TintMintDark,
    lavender = NotionColors.TintLavenderDark,
    sky = NotionColors.TintSkyDark,
    yellow = NotionColors.TintYellowDark,
    yellowBold = Color(0xFFEAB308),
    heroBg = Color(0xFF0D1321)
)

val LocalNotionColors = staticCompositionLocalOf { LightExtended }

private val LightColorScheme = lightColorScheme(
    primary = NotionColors.PrimaryPurple,
    onPrimary = Color.White,
    background = NotionColors.CanvasLight,
    onBackground = NotionColors.InkLight,
    surface = NotionColors.CanvasLight,
    onSurface = NotionColors.InkLight,
    surfaceVariant = NotionColors.SurfaceLight,
    onSurfaceVariant = NotionColors.SlateLight,
    outline = NotionColors.HairlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8B6BFF),
    onPrimary = Color.White,
    background = NotionColors.CanvasDark,
    onBackground = NotionColors.InkDark,
    surface = NotionColors.SurfaceDark,
    onSurface = NotionColors.InkDark,
    surfaceVariant = Color(0xFF2B2B2B),
    onSurfaceVariant = NotionColors.SlateDark,
    outline = NotionColors.HairlineDark
)

private val NotionTypography = Typography(
    headlineLarge = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp, lineHeight = 31.sp),
    headlineMedium = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp, lineHeight = 27.sp),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Medium, lineHeight = 18.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, lineHeight = 14.sp)
)

@Composable
fun QCPocketMalukuTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val ext = if (darkTheme) DarkExtended else LightExtended
    CompositionLocalProvider(LocalNotionColors provides ext) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NotionTypography,
            content = content
        )
    }
}
