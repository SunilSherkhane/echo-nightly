package dev.brahmkshatriya.echo.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The color roles a glass surface needs. Resolved from [MaterialTheme] so light/dark
 * and the classic/glass schemes all stay in sync.
 */
data class GlassTokens(
    val dark: Boolean,
    val surface: Color,
    val surfaceStrong: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val borderStrong: Color,
    val highlight: Color,
    val shadow: Color,
    val accent: Color,
)

val MaterialTheme.glass: GlassTokens
    @Composable get() {
        val scheme = colorScheme
        val bg = scheme.background
        val dark = bg.red + bg.green + bg.blue < 0.45f
        return if (dark) {
            GlassTokens(
                dark = true,
                surface = Color(0xFF0E1A22).copy(alpha = 0.42f),
                surfaceStrong = Color(0xFF12222C).copy(alpha = 0.58f),
                surfaceSubtle = Color(0xFF0A1218).copy(alpha = 0.30f),
                border = Color.White.copy(alpha = 0.14f),
                borderStrong = Color.White.copy(alpha = 0.26f),
                highlight = Color.White.copy(alpha = 0.10f),
                shadow = Color.Black.copy(alpha = 0.45f),
                accent = scheme.primary,
            )
        } else {
            GlassTokens(
                dark = false,
                surface = Color.White.copy(alpha = 0.58f),
                surfaceStrong = Color.White.copy(alpha = 0.80f),
                surfaceSubtle = Color.White.copy(alpha = 0.34f),
                border = Color.White.copy(alpha = 0.85f),
                borderStrong = Color.White.copy(alpha = 1f),
                highlight = Color.White.copy(alpha = 0.55f),
                shadow = Color(0xFF0B3A4A).copy(alpha = 0.18f),
                accent = scheme.primary,
            )
        }
    }

/**
 * Depth tiers for glass surfaces. Keep a consistent hierarchy: base behind
 * primary content, mid for cards/nav, strong for modals/toasts.
 */
enum class GlassTier(
    val elevation: Dp,
    val radius: Dp,
) {
    Base(elevation = 8.dp, radius = 20.dp),
    Mid(elevation = 20.dp, radius = 24.dp),
    Strong(elevation = 28.dp, radius = 28.dp),
}

/**
 * Draws a frosted-glass panel: a translucent vertical fill, a soft top specular
 * hairline, a diagonal 1dp rim and a deep drop shadow. This is the Compose
 * equivalent of the CSS `glass` recipe — it reads as glass because of the rim
 * and sheen, not because of blur (blur only blurs the layer's own pixels).
 */
@Composable
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(28.dp),
    tier: GlassTier = GlassTier.Mid,
    elevation: Dp = tier.elevation,
    tint: Color = MaterialTheme.glass.surface,
    borderColor: Color = MaterialTheme.glass.border,
    highlight: Color = MaterialTheme.glass.highlight,
    shadowColor: Color = MaterialTheme.glass.shadow,
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = shadowColor,
        spotColor = shadowColor,
    )
    .background(
        Brush.verticalGradient(
            0f to highlight,
            0.35f to tint,
            1f to tint.copy(alpha = (tint.alpha * 0.72f).coerceIn(0f, 1f)),
        ),
        shape = shape,
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.50f),
            0.30f to borderColor.copy(alpha = 0.25f),
            0.70f to borderColor.copy(alpha = 0.18f),
            1f to Color.White.copy(alpha = 0.45f),
        ),
        shape = shape,
    )

/**
 * A frosted-glass panel: translucent tint, a soft top-to-bottom light sheen, a 1dp
 * edge and a deep drop shadow. Works over [LiquidBackground] or any gradient.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    tier: GlassTier = GlassTier.Mid,
    tint: Color = MaterialTheme.glass.surface,
    borderColor: Color = MaterialTheme.glass.border,
    shadowColor: Color = MaterialTheme.glass.shadow,
    shadowElevation: Dp = tier.elevation,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable () -> Unit,
) {
    val tokens = MaterialTheme.glass
    Box(
        modifier = modifier
            .glassSurface(
                shape = shape,
                tier = tier,
                elevation = shadowElevation,
                tint = tint,
                borderColor = borderColor,
                highlight = tokens.highlight,
                shadowColor = shadowColor,
            )
    ) {
        Box(Modifier.fillMaxSize().padding(contentPadding)) {
            content()
        }
    }
}

/**
 * A glass panel that stacks its content in a column and optionally responds to clicks.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(24.dp),
    tier: GlassTier = GlassTier.Mid,
    tint: Color = MaterialTheme.glass.surface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val surface = @Composable {
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            tier = tier,
            tint = tint,
            contentPadding = contentPadding,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content,
            )
        }
    }
    if (onClick != null) {
        Box(modifier = modifier.clickable(onClick = onClick)) { surface() }
    } else {
        Box(modifier = modifier) { surface() }
    }
}

/**
 * Secondary button: a frosted pill with a bright edge and a subtle press scale.
 */
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.glass.surfaceStrong,
    borderColor: Color = MaterialTheme.glass.borderStrong,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "glass-button-scale",
    )
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .scale(scale)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (enabled) tint else scheme.surfaceVariant.copy(alpha = 0.5f))
            .border(
                1.dp,
                if (enabled) borderColor else scheme.outline,
                RoundedCornerShape(24.dp),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) scheme.onSurface else scheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.2.sp,
        )
    }
}

/**
 * Primary "liquid" button: a sweeping gradient, a moving shine and a bouncy press.
 */
@Composable
fun LiquidButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "liquid-button-scale",
    )
    val shineTransition = rememberInfiniteTransition(label = "liquid-shine")
    val shine by shineTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shine",
    )
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .scale(scale)
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF22BBFF),
                        Color(0xFF7B61FF),
                        Color(0xFFFF5DA2),
                        Color(0xFF22BBFF),
                    )
                )
            )
            .shadow(
                18.dp,
                RoundedCornerShape(27.dp),
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.35f),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 30.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        0f to Color.Transparent,
                        shine.coerceIn(0f, 1f) to Color.White.copy(alpha = 0.28f),
                        1f to Color.Transparent,
                    )
                )
        )
        Text(
            text = text,
            color = if (enabled) Color.White else scheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
    }
}

/**
 * An animated, colorful backdrop made of soft blurred blobs. Put this above your
 * content and behind glass surfaces for the full frosted-glass effect.
 */
@Composable
fun LiquidBackground(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    glassStyle: GlassStyle = GlassStyle.Liquid,
    content: @Composable () -> Unit,
) {
    val accentColor = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "liquid")

    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sweep",
    )

    // Base colors and blobs (animated backdrop)
    val baseColors = if (darkTheme) {
        listOf(Color(0xFF05080C), Color(0xFF071018), Color(0xFF05080C))
    } else {
        listOf(Color(0xFFEAF5FF), Color(0xFFF3EEFF), Color(0xFFE9FBFF))
    }

    val blobs = if (darkTheme) {
        listOf(
            Triple(Color(0xFF22BBFF), 0.30f, Alignment.TopStart),
            Triple(Color(0xFF7B61FF), 0.26f, Alignment.TopEnd),
            Triple(Color(0xFFFF5DA2), 0.20f, Alignment.BottomStart),
            Triple(Color(0xFF00E5C0), 0.16f, Alignment.BottomEnd),
        )
    } else {
        listOf(
            Triple(Color(0xFF7FE3FF), 0.55f, Alignment.TopStart),
            Triple(Color(0xFFB9A6FF), 0.48f, Alignment.TopEnd),
            Triple(Color(0xFFFFB3D1), 0.40f, Alignment.BottomStart),
            Triple(Color(0xFF9BFFE8), 0.34f, Alignment.BottomEnd),
        )
    }

    // Style-specific blur and overlay layers
    val blurRadius: Dp = when (glassStyle) {
        GlassStyle.Frosted -> 180.dp
        GlassStyle.Clear -> 120.dp
        GlassStyle.HeavyFrost -> 220.dp
        GlassStyle.Tinted -> 160.dp
        GlassStyle.Smoke -> 140.dp
        GlassStyle.Liquid -> 150.dp
    }
    val sweepAlpha = if (darkTheme) 0.055f else 0.09f
    val vignetteAlpha = if (darkTheme) 0.42f else 0.10f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(baseColors))
    ) {
        blobs.forEachIndexed { index, (color, alpha, alignment) ->
            val local by transition.animateFloat(
                initialValue = if (index % 2 == 0) 0f else 1f,
                targetValue = if (index % 2 == 0) 1f else 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(9000 + index * 2100, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "blob-$index",
            )
            Box(
                Modifier
                    .align(alignment)
                    .offset(
                        x = (local * 70).dp,
                        y = ((1f - local) * 60).dp,
                    )
                    .size(if (darkTheme) 640.dp else 540.dp)
                    .blur(radius = blurRadius)
                    .background(color.copy(alpha = alpha))
            )
        }
        // Soft moving specular sweep, the liquid-light highlight that sells the glass.
        Box(
            Modifier
                .fillMaxSize()
                .rotate(18f)
                .background(
                    Brush.linearGradient(
                        0f to Color.Transparent,
                        sweep to Color.White.copy(alpha = sweepAlpha),
                        1f to Color.Transparent,
                    )
                )
        )
        // Style-specific overlay layers
        when (glassStyle) {
            GlassStyle.Frosted -> Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = if (darkTheme) 0.06f else 0.10f))
            )
            GlassStyle.HeavyFrost -> Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = if (darkTheme) 0.18f else 0.22f))
            )
            GlassStyle.Tinted -> Box(
                Modifier
                    .fillMaxSize()
                    .background(accentColor.copy(alpha = if (darkTheme) 0.10f else 0.14f))
            )
            GlassStyle.Smoke -> Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (darkTheme) 0.18f else 0.22f))
            )
            GlassStyle.Liquid -> Box(
                Modifier
                    .fillMaxSize()
                    .rotate(32f)
                    .background(
                        Brush.linearGradient(
                            0f to Color.Transparent,
                            (sweep + 0.3f) % 1f to Color.White.copy(alpha = if (darkTheme) 0.03f else 0.05f),
                            1f to Color.Transparent,
                        )
                    )
            )
            GlassStyle.Clear -> {}
        }
        // Soft vignette so content stays readable near the edges.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = vignetteAlpha)),
                        radius = 720f,
                    )
                )
        )
        content()
    }
}

/** A 1dp divider that sits naturally on glass. */
@Composable
fun GlassDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        color = MaterialTheme.glass.border,
        thickness = 1.dp,
    )
}