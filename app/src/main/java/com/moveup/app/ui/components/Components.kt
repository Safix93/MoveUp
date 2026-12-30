package com.moveup.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moveup.app.data.MuscleGroup
import com.moveup.app.ui.theme.Danger
import com.moveup.app.ui.theme.Success
import com.moveup.app.util.formatWeightDelta

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = modifier.padding(vertical = 8.dp))
}

/** Carte blanche à coins arrondis. */
@Composable
fun PanelCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    val inner: @Composable () -> Unit = { Column(Modifier.padding(16.dp)) { content() } }
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.large, colors = colors, elevation = CardDefaults.cardElevation(1.dp)) { inner() }
    } else {
        Card(modifier = modifier, shape = MaterialTheme.shapes.large, colors = colors, elevation = CardDefaults.cardElevation(1.dp)) { inner() }
    }
}

@Composable
fun StatCard(icon: ImageVector, tint: Color, label: String, value: String, modifier: Modifier = Modifier) {
    PanelCard(modifier) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = tint) }
        Spacer(Modifier.height(12.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1)
    }
}

/** Pastille ronde avec l'emoji du groupe musculaire. */
@Composable
fun MuscleBadge(muscle: MuscleGroup, size: Int = 44) {
    EmojiBadge(muscle.emoji, muscle.color, size)
}

@Composable
fun EmojiBadge(emoji: String, color: Color, size: Int = 44) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) { Text(emoji, fontSize = (size / 2.2).sp) }
}

/** Écart de charge coloré : « +5 kg » en vert, « −2,5 kg » en rouge. */
@Composable
fun DeltaChip(deltaKg: Double, modifier: Modifier = Modifier) {
    val color = when {
        deltaKg > 0 -> Success
        deltaKg < 0 -> Danger
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(formatWeightDelta(deltaKg), color = color, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun ProgressBar(progress: Float, color: Color = MaterialTheme.colorScheme.primary, height: Int = 12, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(800), label = "progress")
    Box(modifier.fillMaxWidth().height(height.dp).clip(CircleShape).background(color.copy(alpha = 0.15f))) {
        Box(Modifier.fillMaxWidth(animated).height(height.dp).clip(CircleShape).background(color))
    }
}

@Composable
fun EmptyState(emoji: String, title: String, text: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(emoji, fontSize = 48.sp)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}
