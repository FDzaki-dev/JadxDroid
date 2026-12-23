package com.jadxdroid.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private val Background = Color(0xFFE9EDF5)
private val SurfaceTop = Color(0xFFFCFDFF)
private val SurfaceBottom = Color(0xFFE6EBF4)
private val Shade = Color(0x33526080)
private val Highlight = Color(0xFFFFFFFF)

private val colors = lightColorScheme(
    primary = Color(0xFF3046B8),
    onPrimary = Color.White,
    background = Background,
    onBackground = Color(0xFF151A2C),
    surface = Background,
    onSurface = Color(0xFF151A2C),
    onSurfaceVariant = Color(0xFF4A5270),
    error = Color(0xFFB3261E),
)

@Composable
fun JadxDroidTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}

// Static raised surface: one offset shade, a gradient face and a thin highlight, cached until the size changes.
private fun Modifier.raised(): Modifier = drawWithCache {
    val radius = CornerRadius(20.dp.toPx())
    val depth = 4.dp.toPx()
    val face = Brush.linearGradient(listOf(SurfaceTop, SurfaceBottom))
    val border = Stroke(1.dp.toPx())
    onDrawBehind {
        drawRoundRect(Shade, topLeft = Offset(depth, depth), size = size, cornerRadius = radius)
        drawRoundRect(face, cornerRadius = radius)
        drawRoundRect(Highlight, cornerRadius = radius, style = border)
    }
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().raised().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        content()
    }
}
