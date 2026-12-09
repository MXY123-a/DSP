package com.zichun2000.dsplab.lab

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zichun2000.dsplab.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun FilterLabScreen() {
    var cutoff by rememberSaveable { mutableFloatStateOf(0.25f) }
    var n by rememberSaveable { mutableIntStateOf(41) }
    val center = n / 2
    val taps = (0 until n).map { i ->
        val k = i - center
        if (k == 0) 2.0 * cutoff else sin(2.0 * PI * cutoff * k) / (PI * k)
    }
    val dcGain = taps.sum()
    val cutoffMagnitude = responseMagnitude(taps, cutoff.toDouble())
    val stopMagnitude = responseMagnitude(taps, minOf(0.45, cutoff.toDouble() + 0.20))
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.lab_filter), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.filter_intro), style = MaterialTheme.typography.bodyMedium)
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.filter_parameters_heading), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.filter_cutoff, cutoff)); Slider(cutoff, { cutoff = it }, valueRange = 0.05f..0.45f)
            Text(stringResource(R.string.filter_tap_count, n)); Slider(value = n.toFloat(), onValueChange = { newValue -> n = listOf(11, 21, 41, 61).minBy { kotlin.math.abs(it - newValue) } }, valueRange = 11f..61f, steps = 2)
            Text(stringResource(R.string.filter_compare_lengths))
        }}
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.filter_impulse_heading), style = MaterialTheme.typography.titleMedium)
            SignalPlot(taps, Modifier.fillMaxWidth().height(220.dp))
        }}
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.filter_frequency_heading), style = MaterialTheme.typography.titleMedium)
            FrequencyResponsePlot(taps, Modifier.fillMaxWidth().height(240.dp))
            Text(stringResource(R.string.filter_dc_gain, dcGain))
            Text(stringResource(R.string.filter_cutoff_magnitude, cutoffMagnitude))
            Text(stringResource(R.string.filter_stop_magnitude, stopMagnitude))
            Text(if (n >= 41) stringResource(R.string.filter_longer) else stringResource(R.string.filter_shorter))
        }}
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.lab_task_heading), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.filter_task))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { n = 11; cutoff = 0.25f }) { Text("N=11") }
                Button(onClick = { n = 61; cutoff = 0.25f }) { Text("N=61") }
                Button(onClick = { n = 41; cutoff = 0.40f }) { Text("fc=0.40") }
            }
            Text(stringResource(R.string.filter_question))
            Button(onClick = { cutoff = 0.25f; n = 41 }) { Text(stringResource(R.string.lab_reset)) }
        }}
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.lab_reflection_heading), style = MaterialTheme.typography.titleMedium)
            LabResearchPanel("LAB05_FIR", stringResource(R.string.filter_reflection), mapOf("cutoff" to "%.3f".format(cutoff), "tapCount" to n.toString(), "dcGain" to "%.3f".format(dcGain), "cutoffMagnitude" to "%.3f".format(cutoffMagnitude)))
        }}
    }
}

private fun responseMagnitude(taps: List<Double>, normalizedFrequency: Double): Double {
    var real = 0.0
    var imag = 0.0
    taps.forEachIndexed { k, h ->
        val angle = -2.0 * PI * normalizedFrequency * k
        real += h * cos(angle)
        imag += h * sin(angle)
    }
    return sqrt(real * real + imag * imag)
}

@Composable
private fun FrequencyResponsePlot(taps: List<Double>, modifier: Modifier) {
    Canvas(modifier.padding(vertical = 8.dp)) {
        if (taps.isEmpty()) return@Canvas

        val left = 72f
        val right = size.width - 18f
        val top = 24f
        val bottom = size.height - 46f
        val width = right - left
        val height = bottom - top
        val samples = 100
        val values = (0 until samples).map { i -> responseMagnitude(taps, 0.5 * i / (samples - 1)) }
        val maxValue = (values.maxOrNull() ?: 1.0).coerceAtLeast(1e-9)

        val textPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 24f
            isAntiAlias = true
        }
        val smallTextPaint = Paint(textPaint).apply { textSize = 20f }

        drawLine(Color.Black, Offset(left, bottom), Offset(right, bottom), strokeWidth = 2f)
        drawLine(Color.Black, Offset(left, top), Offset(left, bottom), strokeWidth = 2f)

        listOf(0.0, 0.25, 0.50).forEachIndexed { index, value ->
            val x = left + width * index / 2f
            drawLine(Color.Black, Offset(x, bottom - 5f), Offset(x, bottom + 5f), strokeWidth = 1.5f)
            drawContext.canvas.nativeCanvas.drawText("%.2f".format(value), x - 18f, bottom + 25f, smallTextPaint)
        }
        listOf(maxValue, maxValue / 2.0, 0.0).forEach { value ->
            val y = bottom - (value / maxValue).toFloat() * height
            drawLine(Color.Black, Offset(left - 5f, y), Offset(left + 5f, y), strokeWidth = 1.5f)
            drawContext.canvas.nativeCanvas.drawText("%.2f".format(value), 6f, y + 7f, smallTextPaint)
        }

        drawContext.canvas.nativeCanvas.drawText("f / Fs", right - 60f, size.height - 4f, textPaint)
        drawContext.canvas.nativeCanvas.save()
        drawContext.canvas.nativeCanvas.rotate(-90f, 18f, (top + bottom) / 2f)
        drawContext.canvas.nativeCanvas.drawText("|H(f)|", 18f, (top + bottom) / 2f, textPaint)
        drawContext.canvas.nativeCanvas.restore()

        for (i in 0 until samples - 1) {
            val x1 = left + width * i / (samples - 1)
            val x2 = left + width * (i + 1) / (samples - 1)
            val y1 = bottom - (values[i] / maxValue).toFloat() * height
            val y2 = bottom - (values[i + 1] / maxValue).toFloat() * height
            drawLine(Color.Black, Offset(x1, y1), Offset(x2, y2), strokeWidth = 2f)
        }
    }
}
