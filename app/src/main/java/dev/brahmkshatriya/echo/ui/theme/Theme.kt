package dev.brahmkshatriya.echo.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * The visual styles Echo can be presented in.
 *
 * [Classic] keeps the original Echo look (Material 3 color scheme, optional dynamic color).
 * [Glass] and [Liquid] are the frosted-glass / liquid gradients design language. They use
 * translucent surfaces over a colorful backdrop, so they look best when paired with
 * [LiquidBackground].
 */
enum class EchoStyle {
    Classic,
    Glass,
    Liquid,
}

private val EchoLightColors = lightColorScheme(
    primary = Color(0xFF22BBFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBFD5FF),
    onPrimaryContainer = Color(0xFF001E2E),
    secondary = Color(0xFF4D6367),
    background = Color(0xFFFBF8F8),
    surface = Color(0xFFFBF8F8),
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
)

private val EchoDarkColors = darkColorScheme(
    primary = Color(0xFF86DCF9),
    onPrimary = Color(0xFF003641),
    primaryContainer = Color(0xFF114E5A),
    onPrimaryContainer = Color(0xFF86DCF9),
    background = Color(0xFF0A0F10),
    surface = Color(0xFF0A0F10),
    onBackground = Color(0xFFE3E2E6),
    onSurface = Color(0xFFE3E2E6),
)

// Frosted glass on a bright, airy backdrop.
private val GlassLightColors = lightColorScheme(
    primary = Color(0xFF0077E6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBDE9FF),
    onPrimaryContainer = Color(0xFF00202B),
    secondary = Color(0xFF4E6370),
    background = Color(0xFFEAF5FF),
    surface = Color(0xFFF4FAFF),
    onBackground = Color(0xFF10202B),
    onSurface = Color(0xFF10202B),
    surfaceVariant = Color(0xFFDCEBF7),
    onSurfaceVariant = Color(0xFF405663),
    outline = Color(0xFF0077E6).copy(alpha = 0.24f),
    outlineVariant = Color(0xFF0077E6).copy(alpha = 0.12f),
)

// Frosted glass over a deep, luminous backdrop (the "Liquid" look).
private val GlassDarkColors = darkColorScheme(
    primary = Color(0xFF66D9FF),
    onPrimary = Color(0xFF00202B),
    primaryContainer = Color(0xFF114E5A),
    onPrimaryContainer = Color(0xFF66D9FF),
    secondary = Color(0xFF9DB4BF),
    background = Color(0xFF05080C),
    surface = Color(0xFF0B1218),
    onBackground = Color(0xFFE6F4FA),
    onSurface = Color(0xFFE6F4FA),
    surfaceVariant = Color(0xFF16242E),
    onSurfaceVariant = Color(0xFFA9BCC8),
    surfaceContainer = Color(0xFF101E28).copy(alpha = 0.50f),
    surfaceContainerLow = Color(0xFF0D1820).copy(alpha = 0.42f),
    surfaceContainerHigh = Color(0xFF142330).copy(alpha = 0.58f),
    surfaceContainerHighest = Color(0xFF1B2C3A).copy(alpha = 0.64f),
    outline = Color(0xFF66D9FF).copy(alpha = 0.30f),
    outlineVariant = Color(0xFF66D9FF).copy(alpha = 0.14f),
)

// Liquid: more saturated, chromatic accents for the animated backdrop.
private val LiquidLightColors = lightColorScheme(
    primary = Color(0xFF0066CC),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC7E3FF),
    onPrimaryContainer = Color(0xFF001D33),
    secondary = Color(0xFF6B4E8F),
    tertiary = Color(0xFF9E3B6B),
    background = Color(0xFFF2F6FF),
    surface = Color(0xFFF7FAFF),
    onBackground = Color(0xFF10202B),
    onSurface = Color(0xFF10202B),
    surfaceVariant = Color(0xFFE2E9F7),
    onSurfaceVariant = Color(0xFF405663),
    surfaceContainer = Color(0xFFE8F0FF).copy(alpha = 0.58f),
    surfaceContainerLow = Color(0xFFEFF5FF).copy(alpha = 0.48f),
    surfaceContainerHigh = Color(0xFFDDE8FA).copy(alpha = 0.62f),
    surfaceContainerHighest = Color(0xFFD0DDF3).copy(alpha = 0.68f),
    outline = Color(0xFF0066CC).copy(alpha = 0.26f),
    outlineVariant = Color(0xFF0066CC).copy(alpha = 0.14f),
)

private val LiquidDarkColors = darkColorScheme(
    primary = Color(0xFF8FD8FF),
    onPrimary = Color(0xFF00202B),
    primaryContainer = Color(0xFF1D3B5C),
    onPrimaryContainer = Color(0xFFDFF4FF),
    secondary = Color(0xFFCDAEFF),
    tertiary = Color(0xFFFFA8C8),
    background = Color(0xFF05060C),
    surface = Color(0xFF0A0E16),
    onBackground = Color(0xFFE6F4FA),
    onSurface = Color(0xFFE6F4FA),
    surfaceVariant = Color(0xFF1A2432),
    onSurfaceVariant = Color(0xFFB4C2CF),
    surfaceContainer = Color(0xFF111A26).copy(alpha = 0.55f),
    surfaceContainerLow = Color(0xFF0E1620).copy(alpha = 0.46f),
    surfaceContainerHigh = Color(0xFF16212E).copy(alpha = 0.62f),
    surfaceContainerHighest = Color(0xFF1E2A39).copy(alpha = 0.68f),
    outline = Color(0xFF8FD8FF).copy(alpha = 0.32f),
    outlineVariant = Color(0xFF8FD8FF).copy(alpha = 0.15f),
)

@Composable
fun EchoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    amoled: Boolean = false,
    style: EchoStyle = EchoStyle.Classic,
    glassStyle: GlassStyle = GlassStyle.Liquid,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (style) {
        EchoStyle.Classic -> when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            else -> if (darkTheme) EchoDarkColors else EchoLightColors
        }

        EchoStyle.Glass -> if (darkTheme) GlassDarkColors else GlassLightColors
        EchoStyle.Liquid -> if (darkTheme) LiquidDarkColors else LiquidLightColors
    }

    val finalColors = if (amoled) {
        colorScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainer = Color.Black,
            surfaceContainerLow = Color.Black,
            surfaceContainerHigh = Color.Black,
            surfaceContainerHighest = Color.Black,
        )
    } else colorScheme

    MaterialTheme(colorScheme = finalColors, content = content)
}