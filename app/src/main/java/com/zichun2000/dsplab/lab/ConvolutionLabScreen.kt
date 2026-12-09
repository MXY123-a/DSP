package com.zichun2000.dsplab.lab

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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zichun2000.dsplab.R
import com.zichun2000.dsplab.dsp.convolutionStep
import com.zichun2000.dsplab.dsp.convolve
import kotlin.math.max

@Composable
fun ConvolutionLabScreen() {
    var selectedStep by rememberSaveable { mutableIntStateOf(2) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    val x = if (mode == 0) listOf(1.0, 2.0, 1.0) else listOf(1.0, 2.0, 1.0, 0.0)
    val h = if (mode == 0) listOf(1.0, -1.0, 0.5) else listOf(0.25, 0.5, 0.25)
    val y = convolve(x, h)
    val step = selectedStep.coerceIn(0, y.lastIndex)
    val detail = convolutionStep(x, h, step)
    val manual = detail.products.sum()
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.lab_convolution), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.convolution_intro), style = MaterialTheme.typography.bodyMedium)
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.convolution_mode_heading), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { mode = 0; selectedStep = 2 }) { Text(stringResource(R.string.convolution_basic)) }
                Button(onClick = { mode = 1; selectedStep = 2 }) { Text(stringResource(R.string.convolution_smoothing)) }
            }
            Text(if (mode == 0) "x[n] = [1, 2, 1], h[n] = [1, −1, 0.5]" else "x[n] = [1, 2, 1, 0], h[n] = [0.25, 0.5, 0.25]")
            Text(stringResource(R.string.convolution_task))
        }}
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.convolution_step_heading), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.convolution_index, step))
            Slider(value = step.toFloat(), onValueChange = { selectedStep = it.toInt().coerceIn(0, y.lastIndex) }, valueRange = 0f..y.lastIndex.toFloat(), steps = max(0, y.size - 2))
            Text(stringResource(R.string.convolution_products, detail.products.joinToString { "%.2f".format(it) }))
            Text(stringResource(R.string.convolution_sum, manual))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Button(onClick = { selectedStep = 0 }) { Text(stringResource(R.string.convolution_start)) }; Button(onClick = { selectedStep = (step + 1).coerceAtMost(y.lastIndex) }) { Text(stringResource(R.string.convolution_next)) } }
        }}
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.convolution_output_heading), style = MaterialTheme.typography.titleMedium)
            StemPlot(y, selected = step, Modifier.fillMaxWidth().height(220.dp))
            Text("y[n] = ${y.joinToString(prefix = "[", postfix = "]") { "%.2f".format(it) }}")
        }}
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.convolution_interpretation_heading), style = MaterialTheme.typography.titleMedium)
            Text(if (mode == 1) stringResource(R.string.convolution_smoothing_effect) else stringResource(R.string.convolution_basic_effect))
            Text(stringResource(R.string.convolution_comparison, step, manual, y[step]))
        }}
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.lab_reflection_heading), style = MaterialTheme.typography.titleMedium)
            LabResearchPanel("LAB03_CONVOLUTION", stringResource(R.string.convolution_reflection), mapOf("mode" to if (mode == 0) "basic" else "smoothing", "step" to step.toString(), "manualSum" to "%.2f".format(manual)))
        }}
    }
}

@Composable
private fun StemPlot(values: List<Double>, selected: Int, modifier: Modifier) {
    Canvas(modifier.padding(vertical = 8.dp)) {
        if (values.isEmpty()) return@Canvas
        val left = 35f; val right = size.width - 15f; val top = 20f; val bottom = size.height - 20f
        val center = (top + bottom) / 2f; val scale = (bottom - top) / 5f; val width = right - left
        drawLine(Color.Black, Offset(left, center), Offset(right, center), strokeWidth = 2f)
        values.forEachIndexed { i, value ->
            val x = left + width * i / (values.size - 1).coerceAtLeast(1)
            val yPoint = center - value.toFloat() * scale
            drawLine(Color.Black, Offset(x, center), Offset(x, yPoint), strokeWidth = if (i == selected) 5f else 2f)
            drawCircle(Color.Black, if (i == selected) 7f else 5f, Offset(x, yPoint))
        }
    }
}
