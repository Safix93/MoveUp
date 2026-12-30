package com.moveup.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.moveup.app.domain.BodyRegion

/** Rouge utilisé pour les muscles travaillés. */
val MuscleRed = Color(0xFFE11D48)

/**
 * Silhouette (de face ou de dos) avec les muscles [highlight] coloriés en rouge.
 * Formes dessinées dans un repère 100 × 200, mis à l'échelle de la zone disponible.
 */
@Composable
fun BodyFigure(front: Boolean, highlight: Set<BodyRegion>, base: Color, modifier: Modifier = Modifier, accent: Color = MuscleRed) {
    Canvas(modifier) {
        val k = minOf(size.width / 100f, size.height / 200f)
        val dx = (size.width - 100f * k) / 2f
        val dy = (size.height - 200f * k) / 2f
        val skin = base.copy(alpha = base.alpha * 0.5f)
        for (shape in if (front) FRONT_SHAPES else BACK_SHAPES) {
            val r = shape.region
            val color = when {
                r == null -> skin
                r in highlight -> accent
                else -> base
            }
            when (shape) {
                is Shape.Rect -> drawRoundRect(
                    color = color,
                    topLeft = Offset(dx + shape.x1 * k, dy + shape.y1 * k),
                    size = Size((shape.x2 - shape.x1) * k, (shape.y2 - shape.y1) * k),
                    cornerRadius = CornerRadius(shape.r * k),
                )
                is Shape.Circle -> drawCircle(color, radius = shape.r * k, center = Offset(dx + shape.cx * k, dy + shape.cy * k))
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
                    drawPath(p, color)
                }
            }
        }
    }
}

private sealed class Shape(val region: BodyRegion?) {
    class Rect(region: BodyRegion?, val x1: Float, val y1: Float, val x2: Float, val y2: Float, val r: Float) : Shape(region)
    class Circle(region: BodyRegion?, val cx: Float, val cy: Float, val r: Float) : Shape(region)
    /** Polygone : x1, y1, x2, y2… */
    class Poly(region: BodyRegion?, val points: FloatArray) : Shape(region)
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
    Shape.Rect(BodyRegion.CHEST, 33.0f, 38.0f, 49.2f, 56.0f, 6.0f),
    Shape.Rect(BodyRegion.CHEST, 50.8f, 38.0f, 67.0f, 56.0f, 6.0f),
    Shape.Poly(BodyRegion.OBLIQUES, floatArrayOf(33.0f, 58.0f, 39.0f, 59.0f, 39.0f, 88.0f, 34.0f, 84.0f)),
    Shape.Poly(BodyRegion.OBLIQUES, floatArrayOf(66.0f, 84.0f, 61.0f, 88.0f, 61.0f, 59.0f, 67.0f, 58.0f)),
    Shape.Rect(BodyRegion.ABS, 40.5f, 59.0f, 49.2f, 68.0f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 50.8f, 59.0f, 59.5f, 68.0f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 40.5f, 69.5f, 49.2f, 78.5f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 50.8f, 69.5f, 59.5f, 78.5f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 40.5f, 80.0f, 49.2f, 89.0f, 3.0f),
    Shape.Rect(BodyRegion.ABS, 50.8f, 80.0f, 59.5f, 89.0f, 3.0f),
    Shape.Rect(BodyRegion.BICEPS, 16.0f, 45.0f, 26.5f, 73.0f, 6.0f),
    Shape.Rect(BodyRegion.BICEPS, 73.5f, 45.0f, 84.0f, 73.0f, 6.0f),
    Shape.Rect(BodyRegion.QUADS, 34.0f, 100.0f, 45.5f, 144.0f, 7.0f),
    Shape.Rect(BodyRegion.QUADS, 54.5f, 100.0f, 66.0f, 144.0f, 7.0f),
    Shape.Rect(BodyRegion.ADDUCTORS, 46.0f, 102.0f, 49.4f, 132.0f, 2.0f),
    Shape.Rect(BodyRegion.ADDUCTORS, 50.6f, 102.0f, 54.0f, 132.0f, 2.0f),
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
    Shape.Rect(BodyRegion.TRICEPS, 16.0f, 45.0f, 26.5f, 73.0f, 6.0f),
    Shape.Rect(BodyRegion.TRICEPS, 73.5f, 45.0f, 84.0f, 73.0f, 6.0f),
    Shape.Rect(BodyRegion.GLUTES, 33.0f, 92.0f, 49.2f, 108.0f, 8.0f),
    Shape.Rect(BodyRegion.GLUTES, 50.8f, 92.0f, 67.0f, 108.0f, 8.0f),
    Shape.Rect(BodyRegion.HAMSTRINGS, 34.0f, 109.5f, 49.0f, 144.0f, 7.0f),
    Shape.Rect(BodyRegion.HAMSTRINGS, 51.0f, 109.5f, 66.0f, 144.0f, 7.0f),
    Shape.Rect(BodyRegion.CALVES, 36.0f, 146.0f, 48.0f, 178.0f, 7.0f),
    Shape.Rect(BodyRegion.CALVES, 52.0f, 146.0f, 64.0f, 178.0f, 7.0f),
)
