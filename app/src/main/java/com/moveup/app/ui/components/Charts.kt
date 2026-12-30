package com.moveup.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min

/**
 * Histogramme interactif : touchez une barre pour afficher sa valeur.
 * [header] reçoit l'index de la barre sélectionnée et affiche son détail au-dessus.
 */
@Composable
fun BarChart(
    values: List<Double>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    header: @Composable (Int) -> Unit,
) {
    if (values.isEmpty()) return
    var selected by remember(values) { mutableStateOf(values.lastIndex) }
    val grow = remember(values) { Animatable(0f) }
    LaunchedEffect(values) { grow.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
    val maxValue = (values.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
    val primary = MaterialTheme.colorScheme.primary
    val muted = primary.copy(alpha = 0.28f)

    Column(modifier) {
        header(selected)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(150.dp)) {
            Canvas(
                Modifier.fillMaxSize().pointerInput(values) {
                    detectTapGestures { pos ->
                        val slot = size.width / values.size
                        selected = (pos.x / slot).toInt().coerceIn(0, values.lastIndex)
                    }
                }
            ) {
                val slot = size.width / values.size
                val barW = slot * 0.55f
                values.forEachIndexed { i, v ->
                    val h = size.height * (v / maxValue).toFloat() * grow.value
                    drawRoundRect(
                        color = if (i == selected) primary else muted,
                        topLeft = Offset(slot * i + (slot - barW) / 2, size.height - h),
                        size = Size(barW, h.coerceAtLeast(3f)),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            labels.forEachIndexed { i, l ->
                Text(
                    l,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (i == selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).clickable { selected = i },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Courbe de progression : touchez un point pour afficher sa valeur. */
@Composable
fun LineChart(
    values: List<Double>,
    modifier: Modifier = Modifier,
    header: @Composable (Int) -> Unit,
) {
    if (values.isEmpty()) return
    var selected by remember(values) { mutableStateOf(values.lastIndex) }
    val reveal = remember(values) { Animatable(0f) }
    LaunchedEffect(values) { reveal.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    val primary = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val surface = MaterialTheme.colorScheme.surface

    Column(modifier) {
        header(selected)
        Spacer(Modifier.height(12.dp))
        Canvas(
            Modifier.fillMaxWidth().height(180.dp).pointerInput(values) {
                detectTapGestures { pos ->
                    if (values.size == 1) { selected = 0; return@detectTapGestures }
                    val step = size.width / (values.size - 1).toFloat()
                    selected = ((pos.x + step / 2) / step).toInt().coerceIn(0, values.lastIndex)
                }
            }
        ) {
            val pad = 10.dp.toPx()
            val minV = values.min()
            val maxV = values.max()
            val range = (maxV - minV).takeIf { it > 0 } ?: 1.0
            val w = size.width - pad * 2
            val h = size.height - pad * 2
            fun point(i: Int): Offset {
                val x = if (values.size == 1) size.width / 2 else pad + w * i / (values.size - 1)
                val y = if (maxV == minV) size.height / 2 else pad + h * (1 - ((values[i] - minV) / range).toFloat())
                return Offset(x, y)
            }
            // Lignes de repère
            for (k in 0..3) {
                val y = pad + h * k / 3
                drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }
            // Courbe et zone remplie (révélées de gauche à droite)
            val shown = ((values.size - 1) * reveal.value).toInt()
            if (values.size > 1) {
                val line = Path().apply {
                    moveTo(point(0).x, point(0).y)
                    for (i in 1..shown) lineTo(point(i).x, point(i).y)
                }
                val area = Path().apply {
                    addPath(line)
                    lineTo(point(shown).x, size.height)
                    lineTo(point(0).x, size.height)
                    close()
                }
                drawPath(area, primary.copy(alpha = 0.12f))
                drawPath(line, primary, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            for (i in 0..shown) {
                val p = point(i)
                val sel = i == selected
                drawCircle(primary, radius = if (sel) 7.dp.toPx() else 4.dp.toPx(), center = p)
                if (sel) drawCircle(surface, radius = 3.dp.toPx(), center = p)
            }
        }
    }
}

data class Slice(val label: String, val value: Float, val color: Color, val detail: String)

/** Anneau interactif : touchez un segment ou une ligne de légende pour voir son détail. */
@Composable
fun DonutChart(slices: List<Slice>, centerLabel: String, centerValue: String, modifier: Modifier = Modifier) {
    var selected by remember(slices) { mutableStateOf<Int?>(null) }
    val sweep = remember(slices) { Animatable(0f) }
    LaunchedEffect(slices) { sweep.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    val total = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(0.0001f)
    val track = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier) {
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Canvas(
                Modifier.size(200.dp).pointerInput(slices) {
                    detectTapGestures { pos ->
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = min(size.width, size.height) / 2f
                        val dist = hypot(pos.x - c.x, pos.y - c.y)
                        if (dist < r * 0.55f || dist > r) { selected = null; return@detectTapGestures }
                        var angle = Math.toDegrees(atan2((pos.y - c.y).toDouble(), (pos.x - c.x).toDouble())).toFloat() + 90f
                        if (angle < 0) angle += 360f
                        var acc = 0f
                        slices.forEachIndexed { i, s ->
                            acc += s.value / total * 360f
                            if (angle <= acc) { selected = if (selected == i) null else i; return@detectTapGestures }
                        }
                    }
                }
            ) {
                val stroke = size.minDimension * 0.16f
                val inset = stroke * 0.75f
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                var start = -90f
                slices.forEachIndexed { i, s ->
                    val angle = s.value / total * 360f * sweep.value
                    val isSel = selected == i
                    drawArc(
                        color = s.color.copy(alpha = if (selected == null || isSel) 1f else 0.35f),
                        startAngle = start + 0.8f,
                        sweepAngle = (angle - 1.6f).coerceAtLeast(0.1f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(if (isSel) stroke * 1.35f else stroke),
                    )
                    start += angle
                }
            }
            val sel = selected?.let { slices.getOrNull(it) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(sel?.label ?: centerLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(sel?.detail ?: centerValue, style = MaterialTheme.typography.titleLarge)
            }
        }
        Spacer(Modifier.height(12.dp))
        slices.forEachIndexed { i, s ->
            Row(
                Modifier.fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { selected = if (selected == i) null else i }
                    .background(if (selected == i) s.color.copy(alpha = 0.10f) else Color.Transparent)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(s.color))
                Spacer(Modifier.width(10.dp))
                Text(s.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text("${(s.value / total * 100).toInt()} %", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Text(s.detail, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
