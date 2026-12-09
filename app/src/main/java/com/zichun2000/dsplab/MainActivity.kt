package com.zichun2000.dsplab

import android.os.Bundle
import androidx.annotation.StringRes
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zichun2000.dsplab.dsp.SignalParameters
import com.zichun2000.dsplab.dsp.SignalType
import com.zichun2000.dsplab.dsp.generateDiscreteSignal
import com.zichun2000.dsplab.lab.ConvolutionLabScreen
import com.zichun2000.dsplab.lab.DftLabScreen
import com.zichun2000.dsplab.lab.FilterLabScreen
import com.zichun2000.dsplab.lab.LabResearchPanel
import com.zichun2000.dsplab.lab.ResearchDashboard
import com.zichun2000.dsplab.lab.SamplingLabScreen
import com.zichun2000.dsplab.lab.SignalPlot
import com.zichun2000.dsplab.lab.StudyScreen
import kotlin.math.PI

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app uses a light theme; keep status icons visible above the toolbar.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.DKGRAY
            )
        )
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { DspLabApp() } } }
    }
}

private enum class Section { HOME, LABS, STUDY, RESEARCH }
private enum class Lab(
    val number: String,
    @StringRes val title: Int,
    @StringRes val description: Int
) {
    SIGNAL("01", R.string.lab_signals, R.string.lab_signals_description),
    SAMPLING("02", R.string.lab_sampling, R.string.lab_sampling_description),
    CONVOLUTION("03", R.string.lab_convolution, R.string.lab_convolution_description),
    DFT("04", R.string.lab_dft, R.string.lab_dft_description),
    FILTER("05", R.string.lab_filter, R.string.lab_filter_description)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DspLabApp() {
    var section by rememberSaveable { mutableStateOf(Section.HOME) }
    var selectedLab by rememberSaveable { mutableStateOf<Lab?>(null) }
    val showLab = selectedLab != null
    Scaffold(
        topBar = {
            // Default TopAppBar insets now handle the status bar directly.
            val lab = selectedLab
            if (lab != null) {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(
                                R.string.lab_toolbar_title, lab.number, stringResource(lab.title)
                            ),
                            maxLines = 2
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { selectedLab = null }) {
                            Icon(Icons.Default.ArrowBack, stringResource(R.string.nav_back))
                        }
                    }
                )
            } else {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_title),
                            maxLines = 2
                        )
                    }
                )
            }
        },
        bottomBar = {
            if (!showLab) {
                NavigationBar(Modifier.navigationBarsPadding()) {
                    NavigationBarItem(
                        selected = section == Section.HOME,
                        onClick = { section = Section.HOME },
                        icon = { Icon(Icons.Default.Home, null) },
                        label = { Text(stringResource(R.string.nav_home)) }
                    )
                    NavigationBarItem(
                        selected = section == Section.LABS,
                        onClick = { section = Section.LABS },
                        icon = { Icon(Icons.Default.List, null) },
                        label = { Text(stringResource(R.string.nav_labs)) }
                    )
                    NavigationBarItem(
                        selected = section == Section.STUDY,
                        onClick = { section = Section.STUDY },
                        icon = { Icon(Icons.Default.Home, null) },
                        label = { Text(stringResource(R.string.nav_study)) }
                    )
                    NavigationBarItem(
                        selected = section == Section.RESEARCH,
                        onClick = { section = Section.RESEARCH },
                        icon = { Icon(Icons.Default.List, null) },
                        label = { Text(stringResource(R.string.nav_research)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            if (selectedLab != null) when (selectedLab!!) {
                Lab.SIGNAL -> SignalLabScreen()
                Lab.SAMPLING -> SamplingLabScreen()
                Lab.CONVOLUTION -> ConvolutionLabScreen()
                Lab.DFT -> DftLabScreen()
                Lab.FILTER -> FilterLabScreen()
            } else when (section) {
                Section.HOME -> HomeScreen(onLabs = { section = Section.LABS }, onStudy = { section = Section.STUDY })
                Section.LABS -> LabsScreen { selectedLab = it }
                Section.STUDY -> StudyScreen()
                Section.RESEARCH -> ResearchDashboard()
            }
        }
    }
}

@Composable
private fun HomeScreen(onLabs: () -> Unit, onStudy: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.home_heading), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.home_intro), style = MaterialTheme.typography.bodyLarge)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.home_lab_count), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.home_lab_path))
                Button(onClick = onLabs, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.home_explore_labs))
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.study_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.home_study_description))
                OutlinedButton(onClick = onStudy, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.home_start_study))
                }
            }
        }
        Text(stringResource(R.string.home_note), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun LabsScreen(onSelect: (Lab) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.labs_heading), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.labs_intro))
        Lab.entries.forEach { lab ->
            Card(onClick = { onSelect(lab) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(lab.number, style = MaterialTheme.typography.titleLarge)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(lab.title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(lab.description), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignalLabScreen() {
    var typeIndex by rememberSaveable { mutableIntStateOf(0) }
    var amplitude by rememberSaveable { mutableFloatStateOf(1f) }
    var frequency by rememberSaveable { mutableFloatStateOf(2f) }
    var phaseDegrees by rememberSaveable { mutableFloatStateOf(0f) }
    var decay by rememberSaveable { mutableFloatStateOf(0.06f) }
    var sampleCount by rememberSaveable { mutableIntStateOf(32) }
    val type = SignalType.entries[typeIndex]
    val phase = phaseDegrees * PI.toFloat() / 180f
    val values = generateDiscreteSignal(type, sampleCount, SignalParameters(amplitude.toDouble(), frequency.toDouble(), phase.toDouble(), decay.toDouble()))
    val mean = values.average()
    val maxValue = values.maxOrNull() ?: 0.0
    val minValue = values.minOrNull() ?: 0.0
    val peakToPeak = maxValue - minValue
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.lab_signals), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.signal_intro), style = MaterialTheme.typography.bodyMedium)
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.signal_type_heading), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SignalType.entries.forEachIndexed { index, signalType ->
                        FilterChip(
                            selected = index == typeIndex,
                            onClick = { typeIndex = index },
                            label = { Text(stringResource(signalTypeLabel(signalType))) }
                        )
                    }
                }
            }
        }
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.signal_parameters_heading), style = MaterialTheme.typography.titleMedium)
                ParameterSlider(stringResource(R.string.label_amplitude), amplitude, 0.1f..2f, "%.2f") {
                    amplitude = it
                }
                if (type == SignalType.SINE) {
                    ParameterSlider(stringResource(R.string.label_frequency), frequency, 0.25f..12f, "%.2f") {
                        frequency = it
                    }
                    ParameterSlider(stringResource(R.string.label_phase), phaseDegrees, 0f..360f, "%.0f°") {
                        phaseDegrees = it
                    }
                }
                if (type == SignalType.EXPONENTIAL) {
                    ParameterSlider(stringResource(R.string.label_decay), decay, 0.01f..0.20f, "%.2f") {
                        decay = it
                    }
                }
                Text(stringResource(R.string.label_sample_count, sampleCount))
                Slider(
                    value = sampleCount.toFloat(),
                    onValueChange = { sampleCount = it.toInt().coerceIn(16, 64) },
                    valueRange = 16f..64f,
                    steps = 11
                )
            }
        }
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.signal_visualization_heading), style = MaterialTheme.typography.titleMedium)
                SignalPlot(values, Modifier.fillMaxWidth().height(220.dp))
                Text(stringResource(R.string.signal_samples_shown, sampleCount))
            }
        }
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.signal_observation_heading), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.signal_extrema, maxValue, minValue))
                Text(stringResource(R.string.signal_mean_peak, mean, peakToPeak))
                Text(stringResource(R.string.signal_task))
                Button(
                    onClick = {
                        amplitude = 1f
                        frequency = 2f
                        phaseDegrees = 0f
                        decay = 0.06f
                        sampleCount = 32
                    }
                ) { Text(stringResource(R.string.lab_reset)) }
            }
        }
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.lab_reflection_heading), style = MaterialTheme.typography.titleMedium)
                LabResearchPanel(
                    labId = "LAB01_SIGNALS",
                    question = stringResource(R.string.signal_reflection),
                    parameters = mapOf(
                        "signalType" to type.displayName,
                        "amplitude" to "%.2f".format(amplitude),
                        "frequency" to "%.2f".format(frequency),
                        "phaseDegrees" to "%.0f".format(phaseDegrees),
                        "samples" to sampleCount.toString(),
                        "mean" to "%.3f".format(mean),
                        "peakToPeak" to "%.3f".format(peakToPeak)
                    )
                )
            }
        }
    }
}

@Composable
private fun ParameterSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: String,
    onValueChange: (Float) -> Unit
) {
    Text(stringResource(R.string.parameter_value, label, format.format(value)))
    Slider(value = value, onValueChange = onValueChange, valueRange = range)
}

@StringRes
private fun signalTypeLabel(type: SignalType): Int = when (type) {
    SignalType.SINE -> R.string.signal_sine
    SignalType.IMPULSE -> R.string.signal_impulse
    SignalType.STEP -> R.string.signal_step
    SignalType.EXPONENTIAL -> R.string.signal_exponential
}
