
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6200EE),
    secondary = Color(0xFF03DAC6),
    tertiary = Color(0xFF3700B3)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EE),
    secondary = Color(0xFF03DAC6),
    tertiary = Color(0xFF3700B3)
)

val AltronShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(16.dp)
)

val AltronTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)

object AltronColors {
    val AccentCyan = Color(0xFF03DAC6)
    val PrimaryText = Color(0xFFFFFFFF)
    val SecondaryText = Color(0xFFB0B0B6)
    val AccentIndigo = Color(0xFF5C6BC0)
    val BadgeCyanBg = Color(0xFF1A7A75)
    val BadgeCyanText = Color(0xFF80F0EA)
    val BadgePurpleBg = Color(0xFF5D4037)
    val BadgePurpleText = Color(0xFFD7CCC8)
    val ScreenBackgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1E1E24),
            Color(0xFF121216)
        )
    )
}

fun Modifier.lightGlassSurface(
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp),
    backgroundColor: Color = Color.White.copy(alpha = 0.08f),
    elevation: Dp = 8.dp
): Modifier = this
    .shadow(elevation = elevation, shape = shape)
    .clip(shape)
    .background(backgroundColor)

@Composable
fun AltronTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = AltronShapes,
        typography = AltronTypography,
        content = content
    )
}
