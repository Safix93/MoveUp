package com.moveup.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.moveup.app.domain.BodyRegion

/** Rouge utilisé pour les muscles travaillés. */
val MuscleRed = Color(0xFFE11D48)

/**
 * Silhouette simplifiée (de face ou de dos) avec les muscles [highlight] coloriés en rouge.
 * Dessinée dans un repère 100 × 200, mis à l'échelle de la zone disponible.
 */
@Composable
fun BodyFigure(front: Boolean, highlight: Set<BodyRegion>, base: Color, modifier: Modifier = Modifier, accent: Color = MuscleRed) {
    Canvas(modifier) {
        val k = minOf(size.width / 100f, size.height / 200f)
        val dx = (size.width - 100f * k) / 2f
        val dy = (size.height - 200f * k) / 2f
        val body = BodyPainter(this, k, dx, dy)
        fun c(r: BodyRegion?) = if (r != null && r in highlight) accent else base
        val skin = base.copy(alpha = base.alpha * 0.55f)

        // Tête et cou
        body.circle(50f, 16f, 11f, skin)
        body.rect(45f, 26f, 55f, 34f, 2f, skin)
        // Avant-bras et tibias (jamais travaillés ici)
        body.rect(14f, 76f, 24f, 110f, 5f, skin)
        body.rect(76f, 76f, 86f, 110f, 5f, skin)
        body.rect(36f, 146f, 48f, 192f, 6f, if (front) skin else c(BodyRegion.CALVES))
        body.rect(52f, 146f, 64f, 192f, 6f, if (front) skin else c(BodyRegion.CALVES))
        // Tronc
        body.rect(31f, 34f, 69f, 94f, 10f, skin)

        if (front) {
            // Pectoraux
            body.rect(33f, 38f, 49f, 56f, 6f, c(BodyRegion.CHEST))
            body.rect(51f, 38f, 67f, 56f, 6f, c(BodyRegion.CHEST))
            // Abdos : 3 rangées de 2
            for (row in 0..2) {
                val y = 59f + row * 10.5f
                body.rect(40f, y, 49f, y + 9f, 3f, c(BodyRegion.ABS))
                body.rect(51f, y, 60f, y + 9f, 3f, c(BodyRegion.ABS))
            }
            // Bras (biceps)
            body.rect(16f, 44f, 27f, 74f, 6f, c(BodyRegion.BICEPS))
            body.rect(73f, 44f, 84f, 74f, 6f, c(BodyRegion.BICEPS))
            // Bassin et cuisses (quadriceps)
            body.rect(33f, 92f, 67f, 104f, 6f, skin)
            body.rect(34f, 100f, 49f, 144f, 7f, c(BodyRegion.QUADS))
            body.rect(51f, 100f, 66f, 144f, 7f, c(BodyRegion.QUADS))
        } else {
            // Dos (grand dorsal, en V)
            body.path(listOf(33f to 38f, 67f to 38f, 61f to 86f, 39f to 86f), c(BodyRegion.BACK))
            // Bras (triceps)
            body.rect(16f, 44f, 27f, 74f, 6f, c(BodyRegion.TRICEPS))
            body.rect(73f, 44f, 84f, 74f, 6f, c(BodyRegion.TRICEPS))
            // Fessiers et ischios
            body.rect(33f, 90f, 49f, 106f, 7f, c(BodyRegion.GLUTES))
            body.rect(51f, 90f, 67f, 106f, 7f, c(BodyRegion.GLUTES))
            body.rect(34f, 107f, 49f, 144f, 7f, c(BodyRegion.HAMSTRINGS))
            body.rect(51f, 107f, 66f, 144f, 7f, c(BodyRegion.HAMSTRINGS))
        }
        // Épaules (deltoïdes), visibles des deux côtés
        body.circle(27f, 41f, 7.5f, c(BodyRegion.DELTS))
        body.circle(73f, 41f, 7.5f, c(BodyRegion.DELTS))
    }
}

private class BodyPainter(val scope: DrawScope, val k: Float, val dx: Float, val dy: Float) {
    fun rect(x1: Float, y1: Float, x2: Float, y2: Float, r: Float, color: Color) {
        scope.drawRoundRect(
            color = color,
            topLeft = Offset(dx + x1 * k, dy + y1 * k),
            size = Size((x2 - x1) * k, (y2 - y1) * k),
            cornerRadius = CornerRadius(r * k),
        )
    }

    fun circle(cx: Float, cy: Float, r: Float, color: Color) {
        scope.drawCircle(color, radius = r * k, center = Offset(dx + cx * k, dy + cy * k))
    }

    fun path(points: List<Pair<Float, Float>>, color: Color) {
        val p = Path().apply {
            points.forEachIndexed { i, (x, y) ->
                if (i == 0) moveTo(dx + x * k, dy + y * k) else lineTo(dx + x * k, dy + y * k)
            }
            close()
        }
        scope.drawPath(p, color)
    }
}
