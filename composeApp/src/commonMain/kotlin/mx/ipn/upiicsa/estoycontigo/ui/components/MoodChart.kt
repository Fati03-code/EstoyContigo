package mx.ipn.upiicsa.estoycontigo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.ui.theme.AppTheme
import mx.ipn.upiicsa.estoycontigo.ui.theme.colors

/** Punto de la gráfica: [x] de 0 a 1 y [level] de 1 (muy mal) a 5 (muy bien). */
data class ChartPoint(val x: Float, val level: Float, val emotion: Emotion)

/** Nivel de bienestar de 1 (muy mal) a 5 (muy bien). */
val Emotion.wellbeing: Int get() = 6 - intensity

fun emotionForLevel(level: Float): Emotion {
    val rounded = kotlin.math.round(level).toInt().coerceIn(1, 5)
    return Emotion.entries.first { it.wellbeing == rounded }
}

@Composable
fun MoodChart(
    points: List<ChartPoint>,
    xLabels: List<Pair<Float, String>>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val dark = AppTheme.extra.isDark
    val grid = MaterialTheme.colorScheme.outlineVariant
    val line = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier.semantics(mergeDescendants = true) { contentDescription = description }) {
        Row(Modifier.fillMaxWidth().height(150.dp)) {
            Column(Modifier.fillMaxHeight().width(56.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween) {
                Text("Muy bien", style = MaterialTheme.typography.labelSmall, color = labelColor)
                Text("Neutral", style = MaterialTheme.typography.labelSmall, color = labelColor)
                Text("Muy mal", style = MaterialTheme.typography.labelSmall, color = labelColor)
            }
            Canvas(Modifier.weight(1f).fillMaxHeight().padding(vertical = 8.dp, horizontal = 6.dp)) {
                fun y(level: Float) = size.height * (5f - level) / 4f
                for (l in 1..5) {
                    drawLine(grid, Offset(0f, y(l.toFloat())), Offset(size.width, y(l.toFloat())), strokeWidth = 1f,
                        pathEffect = if (l == 3) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
                }
                val sorted = points.sortedBy { it.x }
                sorted.zipWithNext().forEach { (a, b) ->
                    drawLine(line.copy(alpha = 0.6f), Offset(a.x * size.width, y(a.level)), Offset(b.x * size.width, y(b.level)), strokeWidth = 5f)
                }
                sorted.forEach { p ->
                    val c = Offset(p.x * size.width, y(p.level))
                    drawCircle(p.emotion.colors(dark).base, radius = 11f, center = c)
                    drawCircle(line, radius = 11f, center = c, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 62.dp, end = 6.dp)) {
            Box(Modifier.fillMaxWidth()) {
                XLabels(xLabels)
            }
        }
    }
}

@Composable
private fun XLabels(labels: List<Pair<Float, String>>) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Layout(
        content = { labels.forEach { (_, t) -> Text(t, style = MaterialTheme.typography.labelSmall, color = color) } },
        modifier = Modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        val h = placeables.maxOfOrNull { it.height } ?: 0
        layout(constraints.maxWidth, h) {
            placeables.forEachIndexed { i, pl ->
                val x = (labels[i].first * constraints.maxWidth - pl.width / 2).toInt()
                pl.place(x.coerceIn(0, (constraints.maxWidth - pl.width).coerceAtLeast(0)), 0)
            }
        }
    }
}
