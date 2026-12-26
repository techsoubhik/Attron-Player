package com.altron.player.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AltronColors {
    val BackgroundTop = Color(0xFFECEEFF)
    val BackgroundBottom = Color(0xFFF5F6FD)

    val GlassCardSurface = Color(0xE6FFFFFF)
    val GlassCardBorder = Color(0xFFFFFFFF)
    val GlassPillSurface = Color(0xCCF4F6FF)

    val PlayerGlassDark = Color(0x7A2A3548)
    val PlayerGlassBorder = Color(0x80FFFFFF)
    val PlayerDockSurface = Color(0xEBEEF1FA)

    val NavDockBackground = Color(0xFF171923)
    val NavActiveBubble = Color(0xFFFFFFFF)
    val NavInactiveContent = Color(0xFFA0A6BA)

    val PrimaryText = Color(0xFF171B36)
    val SecondaryText = Color(0xFF6B7394)

    val AccentIndigo = Color(0xFF5D5FEF)
    val AccentPurple = Color(0xFF6F5CEB)
    val AccentCyan = Color(0xFF38BDF8)

    val BadgePurpleBg = Color(0xFFECEBFF)
    val BadgePurpleText = Color(0xFF5D5FEF)
    val BadgeCyanBg = Color(0xFFE0F2FE)
    val BadgeCyanText = Color(0xFF0284C7)

    val FolderLavender = Color(0xFFDFDFFA)
    val FolderSky = Color(0xFFBFE0FA)
    val FolderAmber = Color(0xFFFCE09C)
    val FolderRose = Color(0xFFF9B9D1)

    val FolderPastels = listOf(FolderLavender, FolderSky, FolderAmber, FolderRose)

    val ScreenBackgroundBrush = Brush.verticalGradient(
        colors = listOf(BackgroundTop, BackgroundBottom)
    )
}

private val AltronLightColorScheme = lightColorScheme(
    primary = AltronColors.AccentIndigo,
    onPrimary = Color.White,
    secondary = AltronColors.AccentCyan,
    onSecondary = Color.White,
    background = AltronColors.BackgroundBottom,
    onBackground = AltronColors.PrimaryText,
    surface = AltronColors.GlassCardSurface,
    onSurface = AltronColors.PrimaryText,
    surfaceVariant = AltronColors.GlassPillSurface,
    onSurfaceVariant = AltronColors.SecondaryText
)

private val AltronTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp,
        color = AltronColors.PrimaryText
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
        color = AltronColors.PrimaryText
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = AltronColors.PrimaryText
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = AltronColors.SecondaryText
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 12.sp
    )
)

fun Modifier.lightGlassSurface(
    shape: Shape = RoundedCornerShape(20.dp),
    backgroundColor: Color = AltronColors.GlassCardSurface,
    borderColor: Color = AltronColors.GlassCardBorder,
    elevation: Dp = 6.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color(0x1F3E497A),
        spotColor = Color(0x1A3E497A)
    )
    .clip(shape)
    .background(backgroundColor)
    .border(width = 1.dp, color = borderColor, shape = shape)

@Composable
fun AltronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AltronLightColorScheme,
        typography = AltronTypography,
        content = content
    )
}
