package com.moveup.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import com.moveup.app.domain.BodyRegion
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

/** Rouge utilisé pour les muscles travaillés. */
val MuscleRed = Color(0xFFE11D48)

/**
 * Silhouette fixe (de face ou de dos) avec les muscles [highlight] en rouge.
 * Formes dessinées dans un repère 100 × 200, mises à l'échelle de la zone disponible.
 */
@Composable
fun BodyFigure(front: Boolean, highlight: Set<BodyRegion>, base: Color, modifier: Modifier = Modifier, accent: Color = MuscleRed) {
    Canvas(modifier) { drawBody(if (front) FRONT_SHAPES else BACK_SHAPES, highlight, null, base, accent, shaded = false) }
}

/** État de rotation du bonhomme : 0° = face, 180° = dos. */
class BodyRotation internal constructor(internal val angle: Animatable<Float, AnimationVector1D>) {
    val showsBack: Boolean get() = normalized(angle.value) in 90f..270f
    internal val settled: Boolean get() {
        val a = normalized(angle.value)
        return !angle.isRunning && (a < 1f || a > 359f || abs(a - 180f) < 1f)
    }
    suspend fun turn() = angle.animateTo(nearest(angle.value) + 180f, spring(stiffness = 120f))
    internal suspend fun snap() = angle.animateTo(nearest(angle.value), spring(stiffness = 140f))

    private fun nearest(a: Float) = Math.round(a / 180f) * 180f
}

private fun normalized(a: Float): Float = ((a % 360f) + 360f) % 360f

@Composable
fun rememberBodyRotation(): BodyRotation = remember { BodyRotation(Animatable(0f)) }

/**
 * Bonhomme interactif « 3D » : glisser pour le faire tourner (face ↔ dos, avec perspective),
 * toucher un muscle pour le sélectionner. Les muscles ont un dégradé qui leur donne du volume.
 */
@Composable
fun Body3D(
    rotation: BodyRotation,
    selected: Set<BodyRegion>,
    focused: BodyRegion?,
    base: Color,
    onTap: (BodyRegion) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = MuscleRed,
) {
    val scope = rememberCoroutineScope()
    // Toujours appeler la dernière version de onTap (sinon le geste garde la sélection de départ)
    val currentOnTap by rememberUpdatedState(onTap)
    Canvas(
        modifier
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = { scope.launch { rotation.snap() } },
                    onDragCancel = { scope.launch { rotation.snap() } },
                ) { change, dx ->
                    change.consume()
                    scope.launch { rotation.angle.snapTo(rotation.angle.value + dx * 0.5f) }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    if (!rotation.settled) return@detectTapGestures
                    val k = minOf(size.width / 100f, size.height / 200f)
                    val dx = (size.width - 100f * k) / 2f
                    val dy = (size.height - 200f * k) / 2f
                    val x = (pos.x - dx) / k
                    val y = (pos.y - dy) / k
                    val shapes = if (rotation.showsBack) BACK_SHAPES else FRONT_SHAPES
                    shapes.asReversed().firstOrNull { it.region != null && it.contains(x, y) }?.region?.let { currentOnTap(it) }
                }
            }
            .graphicsLayer {
                val a = normalized(rotation.angle.value)
                rotationY = if (a in 90f..270f) a - 180f else if (a > 270f) a - 360f else a
                cameraDistance = 14f * density
            }
    ) {
        drawBody(if (rotation.showsBack) BACK_SHAPES else FRONT_SHAPES, selected, focused, base, accent, shaded = true)
    }
}

private fun DrawScope.drawBody(
    shapes: List<Shape>,
    highlight: Set<BodyRegion>,
    focused: BodyRegion?,
    base: Color,
    accent: Color,
    shaded: Boolean,
) {
    val k = minOf(size.width / 100f, size.height / 200f)
    val dx = (size.width - 100f * k) / 2f
    val dy = (size.height - 200f * k) / 2f
    val skin = base.copy(alpha = base.alpha * 0.5f)
    fun ox(x: Float) = dx + x * k
    fun oy(y: Float) = dy + y * k

    if (shaded) {
        // Ombre au sol
        drawOval(Color.Black.copy(alpha = 0.10f), topLeft = Offset(ox(26f), oy(190f)), size = Size(48f * k, 8f * k))
    }
    for (shape in shapes) {
        val r = shape.region
        val color = when {
            r == null -> skin
            r in highlight -> accent
            else -> base
        }
        val (cx, cy, radius) = shape.bounds()
        val brush: Brush = if (shaded) Brush.radialGradient(
            colors = listOf(lerp(color, Color.White, 0.35f), color, lerp(color, Color.Black, 0.22f)),
            center = Offset(ox(cx - radius * 0.35f), oy(cy - radius * 0.35f)),
            radius = (radius * 1.6f * k).coerceAtLeast(1f),
        ) else androidx.compose.ui.graphics.SolidColor(color)
        drawShape(shape, brush, k, dx, dy)
        if (shaded && r != null && r == focused) {
            drawShape(shape, androidx.compose.ui.graphics.SolidColor(Color.White), k, dx, dy, Stroke(width = 1.2f * k))
        }
    }
}

private fun DrawScope.drawShape(shape: Shape, brush: Brush, k: Float, dx: Float, dy: Float, stroke: Stroke? = null) {
    val style = stroke ?: androidx.compose.ui.graphics.drawscope.Fill
    when (shape) {
        is Shape.Rect -> drawRoundRect(
            brush = brush,
            topLeft = Offset(dx + shape.x1 * k, dy + shape.y1 * k),
            size = Size((shape.x2 - shape.x1) * k, (shape.y2 - shape.y1) * k),
            cornerRadius = CornerRadius(shape.r * k),
            style = style,
        )
        is Shape.Circle -> drawCircle(brush, radius = shape.r * k, center = Offset(dx + shape.cx * k, dy + shape.cy * k), style = style)
        is Shape.Poly -> {
            val p = Path()
            val pts = shape.points
            var i = 0
            while (i < pts.size) {
                val x = dx + pts[i] * k
                val y = dy + pts[i + 1] * k
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                i += 2
            }
            p.close()
            drawPath(p, brush, style = style)
        }
    }
}

private sealed class Shape(val region: BodyRegion?) {
    class Rect(region: BodyRegion?, val x1: Float, val y1: Float, val x2: Float, val y2: Float, val r: Float) : Shape(region)
    class Circle(region: BodyRegion?, val cx: Float, val cy: Float, val r: Float) : Shape(region)
    /** Polygone : x1, y1, x2, y2… */
    class Poly(region: BodyRegion?, val points: FloatArray) : Shape(region)

    /** Centre et demi-taille, pour le dégradé de volume. */
    fun bounds(): Triple<Float, Float, Float> = when (this) {
        is Rect -> Triple((x1 + x2) / 2, (y1 + y2) / 2, maxOf(x2 - x1, y2 - y1) / 2)
        is Circle -> Triple(cx, cy, r)
        is Poly -> {
            val xs = points.filterIndexed { i, _ -> i % 2 == 0 }
            val ys = points.filterIndexed { i, _ -> i % 2 == 1 }
            Triple((xs.min() + xs.max()) / 2, (ys.min() + ys.max()) / 2, maxOf(xs.max() - xs.min(), ys.max() - ys.min()) / 2)
        }
    }

    /** Le point (repère 100 × 200) est-il dans la forme ? */
    fun contains(x: Float, y: Float): Boolean = when (this) {
        is Rect -> x in x1..x2 && y in y1..y2
        is Circle -> hypot(x - cx, y - cy) <= r
        is Poly -> {
            var inside = false
            val n = points.size / 2
            var j = n - 1
            for (i in 0 until n) {
                val xi = points[2 * i]; val yi = points[2 * i + 1]
                val xj = points[2 * j]; val yj = points[2 * j + 1]
                if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) inside = !inside
                j = i
            }
            inside
        }
    }
}

// Formes générées à partir du modèle de silhouette (ordre = ordre de dessin)
private val FRONT_SHAPES = listOf(
    Shape.Circle(null, 50.0f, 15.0f, 11.0f),
    Shape.Rect(null, 44.0f, 24.0f, 56.0f, 34.0f, 2.0f),
    Shape.Rect(null, 31.0f, 32.0f, 69.0f, 95.0f, 11.0f),
    Shape.Rect(null, 33.0f, 90.0f, 67.0f, 106.0f, 7.0f),
    Shape.Rect(BodyRegion.FOREARMS, 13.0f, 76.0f, 24.0f, 110.0f, 5.0f),
    Shape.Rect(BodyRegion.FOREARMS, 76.0f, 76.0f, 87.0f, 110.0f, 5.0f),
    Shape.Rect(null, 36.0f, 146.0f, 48.0f, 192.0f, 6.0f),
    Shape.Rect(null, 52.0f, 146.0f, 64.0f, 192.0f, 6.0f),
    Shape.Poly(BodyRegion.TRAPS, floatArrayOf(44.5f, 24.0f, 33.0f, 35.5f, 45.0f, 35.5f)),
    Shape.Poly(BodyRegion.TRAPS, floatArrayOf(55.0f, 35.5f, 67.0f, 35.5f, 55.5f, 24.0f)),
    Shape.Circle(BodyRegion.SIDE_DELTS, 21.5f, 43.0f, 5.8f),
    Shape.Circle(BodyRegion.SIDE_DELTS, 78.5f, 43.0f, 5.8f),
    Shape.Circle(BodyRegion.FRONT_DELTS, 28.5f, 40.0f, 6.3f),
    Shape.Circle(BodyRegion.FRONT_DELTS, 71.5f, 40.0f, 6.3f),
    Shape.Rect(BodyRegion.CHEST_UPPER, 33.0f, 37.5f, 49.2f, 45.5f, 5.0f),
    Shape.Rect(BodyRegion.CHEST_UPPER, 50.8f, 37.5f, 67.0f, 45.5f, 5.0f),
    Shape.Rect(BodyRegion.CHEST, 33.0f, 46.3f, 49.2f, 56.0f, 5.0f),
    Shape.Rect(BodyRegion.CHEST, 50.8f, 46.3f, 67.0f, 56.0f, 5.0f),
    Shape.Rect(BodyRegion.SERRATUS, 32.5f, 57.0f, 38.5f, 58.6f, 0.8f),
    Shape.Rect(BodyRegion.SERRATUS, 61.5f, 57.0f, 67.5f, 58.6f, 0.8f),
    Shape.Rect(BodyRegion.SERRATUS, 32.5f, 59.2f, 38.5f, 60.800000000000004f, 0.8f),
    Shape.Rect(BodyRegion.SERRATUS, 61.5f, 59.2f, 67.5f, 60.800000000000004f, 0.8f),
    Shape.Rect(BodyRegion.SERRATUS, 32.5f, 61.4f, 38.5f, 63.0f, 0.8f),
    Shape.Rect(BodyRegion.SERRATUS, 61.5f, 61.4f, 67.5f, 63.0f, 0.8f),
    Shape.Poly(BodyRegion.OBLIQUES, floatArrayOf(33.0f, 64.0f, 39.0f, 64.0f, 39.0f, 88.0f, 34.0f, 84.0f)),
    Shape.Poly(BodyRegion.OBLIQUES, floatArrayOf(66.0f, 84.0f, 61.0f, 88.0f, 61.0f, 64.0f, 67.0f, 64.0f)),
    Shape.Rect(BodyRegion.ABS, 40.5f, 59.0f, 49.2f, 68.0f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 50.8f, 59.0f, 59.5f, 68.0f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 40.5f, 69.5f, 49.2f, 78.5f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 50.8f, 69.5f, 59.5f, 78.5f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 40.5f, 80.0f, 49.2f, 89.0f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 50.8f, 80.0f, 59.5f, 89.0f, 3.0f),
    Shape.Rect(BodyRegion.BICEPS, 16.0f, 45.0f, 26.5f, 73.0f, 6.0f),
    Shape.Rect(BodyRegion.BICEPS, 73.5f, 45.0f, 84.0f, 73.0f, 6.0f),
    Shape.Poly(BodyRegion.HIP_FLEXORS, floatArrayOf(38.0f, 94.0f, 46.0f, 95.5f, 47.5f, 101.5f, 42.0f, 103.0f, 37.0f, 99.0f)),
    Shape.Poly(BodyRegion.HIP_FLEXORS, floatArrayOf(63.0f, 99.0f, 58.0f, 103.0f, 52.5f, 101.5f, 54.0f, 95.5f, 62.0f, 94.0f)),
    Shape.Rect(BodyRegion.QUADS, 34.0f, 104.0f, 45.5f, 144.0f, 7.0f),
    Shape.Rect(BodyRegion.QUADS, 54.5f, 104.0f, 66.0f, 144.0f, 7.0f),
    Shape.Rect(BodyRegion.ADDUCTORS, 46.0f, 104.5f, 49.4f, 132.0f, 2.0f),
    Shape.Rect(BodyRegion.ADDUCTORS, 50.6f, 104.5f, 54.0f, 132.0f, 2.0f),
    Shape.Rect(BodyRegion.TIBIALIS, 37.2f, 149.0f, 42.6f, 186.0f, 3.0f),
    Shape.Rect(BodyRegion.TIBIALIS, 57.4f, 149.0f, 62.8f, 186.0f, 3.0f),
)

private val BACK_SHAPES = listOf(
    Shape.Circle(null, 50.0f, 15.0f, 11.0f),
    Shape.Rect(null, 44.0f, 24.0f, 56.0f, 34.0f, 2.0f),
    Shape.Rect(null, 31.0f, 32.0f, 69.0f, 95.0f, 11.0f),
    Shape.Rect(null, 33.0f, 90.0f, 67.0f, 106.0f, 7.0f),
    Shape.Rect(BodyRegion.FOREARMS, 13.0f, 76.0f, 24.0f, 110.0f, 5.0f),
    Shape.Rect(BodyRegion.FOREARMS, 76.0f, 76.0f, 87.0f, 110.0f, 5.0f),
    Shape.Rect(null, 36.0f, 146.0f, 48.0f, 192.0f, 6.0f),
    Shape.Rect(null, 52.0f, 146.0f, 64.0f, 192.0f, 6.0f),
    Shape.Circle(BodyRegion.SIDE_DELTS, 21.5f, 43.0f, 5.8f),
    Shape.Circle(BodyRegion.SIDE_DELTS, 78.5f, 43.0f, 5.8f),
    Shape.Circle(BodyRegion.REAR_DELTS, 28.5f, 40.0f, 6.3f),
    Shape.Circle(BodyRegion.REAR_DELTS, 71.5f, 40.0f, 6.3f),
    Shape.Poly(BodyRegion.LATS, floatArrayOf(33.0f, 59.0f, 39.0f, 62.0f, 44.0f, 58.0f, 46.5f, 66.0f, 45.0f, 78.0f, 41.0f, 86.0f, 36.0f, 80.0f, 34.0f, 70.0f)),
    Shape.Poly(BodyRegion.LATS, floatArrayOf(66.0f, 70.0f, 64.0f, 80.0f, 59.0f, 86.0f, 55.0f, 78.0f, 53.5f, 66.0f, 56.0f, 58.0f, 61.0f, 62.0f, 67.0f, 59.0f)),
    Shape.Poly(BodyRegion.LOWER_BACK, floatArrayOf(43.0f, 74.0f, 57.0f, 74.0f, 56.0f, 86.0f, 50.0f, 92.0f, 44.0f, 86.0f)),
    Shape.Poly(BodyRegion.ROTATOR_CUFF, floatArrayOf(34.0f, 41.0f, 41.0f, 43.5f, 43.0f, 53.0f, 37.0f, 53.0f, 33.0f, 47.0f)),
    Shape.Poly(BodyRegion.ROTATOR_CUFF, floatArrayOf(67.0f, 47.0f, 63.0f, 53.0f, 57.0f, 53.0f, 59.0f, 43.5f, 66.0f, 41.0f)),
    Shape.Poly(BodyRegion.TERES_MAJOR, floatArrayOf(33.0f, 50.0f, 37.0f, 54.5f, 42.0f, 55.5f, 38.0f, 61.0f, 33.0f, 58.0f)),
    Shape.Poly(BodyRegion.TERES_MAJOR, floatArrayOf(67.0f, 58.0f, 62.0f, 61.0f, 58.0f, 55.5f, 63.0f, 54.5f, 67.0f, 50.0f)),
    Shape.Poly(BodyRegion.TRAPS, floatArrayOf(44.0f, 24.0f, 56.0f, 24.0f, 58.0f, 30.0f, 68.0f, 35.0f, 58.0f, 41.0f, 50.0f, 43.0f, 42.0f, 41.0f, 32.0f, 35.0f, 42.0f, 30.0f)),
    Shape.Poly(BodyRegion.MID_TRAPS, floatArrayOf(40.0f, 41.0f, 50.0f, 44.0f, 60.0f, 41.0f, 56.0f, 58.0f, 50.0f, 73.0f, 44.0f, 58.0f)),
    Shape.Poly(BodyRegion.RHOMBOIDS, floatArrayOf(42.5f, 46.0f, 46.8f, 47.5f, 46.8f, 57.0f, 43.6f, 55.0f)),
    Shape.Poly(BodyRegion.RHOMBOIDS, floatArrayOf(56.4f, 55.0f, 53.2f, 57.0f, 53.2f, 47.5f, 57.5f, 46.0f)),
    Shape.Rect(BodyRegion.TRICEPS, 16.0f, 45.0f, 26.5f, 73.0f, 6.0f),
    Shape.Rect(BodyRegion.TRICEPS, 73.5f, 45.0f, 84.0f, 73.0f, 6.0f),
    Shape.Rect(BodyRegion.GLUTES, 33.0f, 94.0f, 49.2f, 108.0f, 8.0f),
    Shape.Rect(BodyRegion.GLUTES, 50.8f, 94.0f, 67.0f, 108.0f, 8.0f),
    Shape.Poly(BodyRegion.GLUTE_MED, floatArrayOf(32.5f, 89.0f, 44.0f, 88.5f, 42.0f, 95.5f, 33.0f, 97.0f)),
    Shape.Poly(BodyRegion.GLUTE_MED, floatArrayOf(67.0f, 97.0f, 58.0f, 95.5f, 56.0f, 88.5f, 67.5f, 89.0f)),
    Shape.Rect(BodyRegion.HAMSTRINGS, 34.0f, 109.5f, 49.0f, 144.0f, 7.0f),
    Shape.Rect(BodyRegion.HAMSTRINGS, 51.0f, 109.5f, 66.0f, 144.0f, 7.0f),
    Shape.Rect(BodyRegion.CALVES, 36.0f, 146.0f, 48.0f, 172.0f, 7.0f),
    Shape.Rect(BodyRegion.CALVES, 52.0f, 146.0f, 64.0f, 172.0f, 7.0f),
    Shape.Rect(BodyRegion.SOLEUS, 37.5f, 171.0f, 46.5f, 187.0f, 4.0f),
    Shape.Rect(BodyRegion.SOLEUS, 53.5f, 171.0f, 62.5f, 187.0f, 4.0f),
)
