package com.verdia.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.log10
import kotlin.math.max

data class BarEntry(val label: String, val value: Int)

/**
 * Gráfico de barras dibujado a mano con Canvas (sin librerías externas).
 * Las barras se animan cuando cambian los datos.
 */
@Composable
fun BarChart(
    entries: List<BarEntry>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    highlightLast: Boolean = true
) {
    val maxValue = max(1, entries.maxOfOrNull { it.value } ?: 1)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.tertiary
    val description = entries.joinToString { "${it.label}: ${it.value}" }

    Column(modifier.semantics { contentDescription = "Gráfico de barras. $description" }) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(160.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            entries.forEachIndexed { index, entry ->
                val target = entry.value / maxValue.toFloat()
                val fraction by animateFloatAsState(target, tween(600), label = "bar")
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (entry.value > 0) entry.value.toString() else "",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Canvas(
                        Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        val radius = CornerRadius(8.dp.toPx())
                        drawRoundRect(trackColor, cornerRadius = radius)
                        val h = size.height * fraction
                        drawRoundRect(
                            color = if (highlightLast && index == entries.lastIndex) highlight else barColor,
                            topLeft = Offset(0f, size.height - h),
                            size = Size(size.width, h),
                            cornerRadius = radius
                        )
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            entries.forEach {
                Text(
                    it.label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Barras horizontales de reparto (p. ej. plantas del jardín por nivel de luz). */
@Composable
fun DistributionBars(entries: List<BarEntry>, modifier: Modifier = Modifier) {
    val total = max(1, entries.sumOf { it.value })
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.secondary
    )
    val track = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        entries.forEachIndexed { i, entry ->
            val fraction by animateFloatAsState(entry.value / total.toFloat(), tween(600), label = "dist")
            Column {
                Row(Modifier.fillMaxWidth()) {
                    Text(entry.label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    Text("${entry.value}", style = MaterialTheme.typography.labelLarge)
                }
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .padding(top = 4.dp)
                ) {
                    val r = CornerRadius(size.height / 2)
                    drawRoundRect(track, cornerRadius = r)
                    drawRoundRect(colors[i % colors.size], size = Size(size.width * fraction, size.height), cornerRadius = r)
                }
            }
        }
    }
}

/**
 * Indicador semicircular para el luxómetro. Usa escala logarítmica porque la luz
 * varía de ~1 lux (noche) a ~100.000 lux (sol directo).
 */
@Composable
fun LightGauge(lux: Float, modifier: Modifier = Modifier) {
    val fraction = (log10(max(lux, 1f)) / 5f).coerceIn(0f, 1f)
    val animated by animateFloatAsState(fraction, tween(400), label = "gauge")
    val track = MaterialTheme.colorScheme.surfaceVariant
    val low = MaterialTheme.colorScheme.secondary
    val high = MaterialTheme.colorScheme.tertiary
    val primary = MaterialTheme.colorScheme.primary

    Box(modifier, contentAlignment = Alignment.BottomCenter) {
        Canvas(Modifier.fillMaxWidth().height(160.dp)) {
            val stroke = 22.dp.toPx()
            val diameter = minOf(size.width, size.height * 2) - stroke
            val topLeft = Offset((size.width - diameter) / 2, stroke / 2)
            val arcSize = Size(diameter, diameter)
            drawArc(track, 180f, 180f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            val color = when {
                animated < 0.6f -> low
                animated < 0.8f -> primary
                else -> high
            }
            drawArc(color, 180f, 180f * animated, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
    }
}

/** Mini gráfico de línea con las últimas lecturas del sensor. */
@Composable
fun Sparkline(values: List<Float>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val fill = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    Canvas(modifier) {
        if (values.size < 2) return@Canvas
        val logs = values.map { log10(max(it, 1f)) }
        val minV = logs.min()
        val maxV = max(logs.max(), minV + 0.1f)
        val stepX = size.width / (logs.size - 1)
        val points = logs.mapIndexed { i, v ->
            Offset(i * stepX, size.height - (v - minV) / (maxV - minV) * size.height)
        }
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val area = Path().apply {
            addPath(line)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }
        drawPath(area, fill)
        drawPath(line, lineColor, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
    }
}
