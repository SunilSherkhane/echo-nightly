package dev.brahmkshatriya.echo.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.brahmkshatriya.echo.R

private data class DemoTrack(
    val title: String,
    val subtitle: String,
    val art: Int,
)

private val demoTracks = listOf(
    DemoTrack("Neon Drive", "Midnight Session • 3:42", R.drawable.art_music),
    DemoTrack("Crystal Waves", "Aqua Pulse • 4:05", R.drawable.art_album),
    DemoTrack("Night Bloom", "Lunar Garden • 3:18", R.drawable.art_music),
)

/**
 * A self-contained showcase for the Glass + Liquid design system.
 * Launch it with:
 * `adb shell am start -n dev.brahmkshatriya.echo.nightly/dev.brahmkshatriya.echo.ui.theme.GlassDemoActivity`
 */
@Composable
fun GlassDemoScreen(
    style: EchoStyle = EchoStyle.Liquid,
    onStyleChange: (EchoStyle) -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { StyleToggle(style, onStyleChange) }
        item { DemoHeader() }
        item { DemoHero() }
        item { DemoSpecs() }
        item { SectionLabel("Tiers") }
        item { DemoTiers() }
        item { SectionLabel("Surfaces") }
        items(demoTracks, key = { it.title }) { track ->
            DemoTrackCard(track)
        }
        item { SectionLabel("Actions") }
        item { DemoActions() }
        item { Spacer(Modifier.height(12.dp)) }
        item {
            Text(
                text = "Built with Compose Material 3 · Echo theme",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StyleToggle(style: EchoStyle, onStyleChange: (EchoStyle) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        EchoStyle.entries.forEach { candidate ->
            val selected = candidate == style
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else Color.Transparent
                    )
                    .clickable { onStyleChange(candidate) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = candidate.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DemoTiers() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassTier.entries.forEach { tier ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                tier = tier,
                contentPadding = PaddingValues(16.dp),
            ) {
                Text(
                    text = tier.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "elevation ${tier.elevation}, radius ${tier.radius}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DemoHeader() {
    GlassSurface(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF22BBFF), Color(0xFF7B61FF), Color(0xFFFF5DA2))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.art_music),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Echo",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Glass & Liquid",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "v3.0.727",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DemoHero() {
    GlassSurface(
        tint = Color(0xFF22BBFF).copy(alpha = 0.18f),
        borderColor = Color(0xFF8BE9FF).copy(alpha = 0.38f),
        shadowElevation = 28.dp,
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Liquid Glass",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Frosted panels, moving light and a liquid backdrop — tuned for Echo's " +
                    "dark, immersive listening. Every surface keeps a soft sheen and a " +
                    "crisp 1dp edge.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            LiquidButton(
                text = "Explore the look",
                onClick = { /* Demo action. */ },
            )
        }
    }
}

@Composable
private fun DemoSpecs() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("120Hz" to "Fluid", "150dp" to "Blur", "60fps" to "Smooth").forEach { (value, label) ->
            GlassCard(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp),
            ) {
                Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun DemoTrackCard(track: DemoTrack) {
    GlassCard(onClick = { /* Demo action. */ }) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF16242E))
            ) {
                Image(
                    painter = painterResource(track.art),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            GlassButton(text = "Play", onClick = { /* Demo action. */ })
        }
    }
}

@Composable
private fun DemoActions() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LiquidButton(text = "Liquid", modifier = Modifier.weight(1f), onClick = { /* Demo action. */ })
        GlassButton(text = "Glass", modifier = Modifier.weight(1f), onClick = { /* Demo action. */ })
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun GlassDemoPreview() {
    EchoTheme(style = EchoStyle.Liquid, darkTheme = true) {
        LiquidBackground(darkTheme = true) {
            GlassDemoScreen()
        }
    }
}