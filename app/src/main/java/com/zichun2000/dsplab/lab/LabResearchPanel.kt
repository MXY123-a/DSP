package com.zichun2000.dsplab.lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zichun2000.dsplab.R

@Composable
fun LabResearchPanel(
    labId: String,
    question: String,
    parameters: Map<String, String> = emptyMap()
) {
    val context = LocalContext.current
    val store = remember(context) { ExperimentRecordStore(context) }
    val startedAtMillis = rememberSaveable(labId) { System.currentTimeMillis() }
    var response by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    var submittedDurationSeconds by remember { mutableStateOf<Long?>(null) }
    val trimmedResponse = response.trim()
    val reflectionReady = trimmedResponse.length >= 20

    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(stringResource(R.string.reflection_response))
        Text(question)
        OutlinedTextField(
            value = response,
            onValueChange = {
                response = it
                submitted = false
                saveFailed = false
                submittedDurationSeconds = null
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            label = { Text(stringResource(R.string.reflection_your_answer)) },
            supportingText = {
                Text(if (reflectionReady) stringResource(R.string.reflection_ready) else stringResource(R.string.reflection_min_chars))
            }
        )
        Button(
            onClick = {
                if (!reflectionReady) return@Button
                val durationSeconds = ((System.currentTimeMillis() - startedAtMillis) / 1000L).coerceAtLeast(1L)
                val researchParameters = parameters + mapOf(
                    "durationSeconds" to durationSeconds.toString()
                )
                val recordSaved = store.save(
                    ExperimentRecord(
                        labId,
                        researchParameters,
                        trimmedResponse
                    )
                )
                val completionSaved = recordSaved && store.markLabCompleted(labId)
                submitted = completionSaved
                saveFailed = !completionSaved
                submittedDurationSeconds = if (completionSaved) durationSeconds else null
            },
            enabled = reflectionReady,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (submitted) stringResource(R.string.reflection_submitted) else stringResource(R.string.reflection_submit)) }
        if (submitted) {
            Text(stringResource(R.string.reflection_saved))
            submittedDurationSeconds?.let { seconds ->
                Text(stringResource(R.string.reflection_duration, seconds / 60, seconds % 60))
            }
        }
        if (saveFailed) Text(stringResource(R.string.reflection_save_failed))
    }
}
