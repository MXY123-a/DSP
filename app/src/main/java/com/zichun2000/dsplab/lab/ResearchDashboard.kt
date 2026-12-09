package com.zichun2000.dsplab.lab

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zichun2000.dsplab.R
import java.util.Locale

@Composable
fun ResearchDashboard() {
    val context = LocalContext.current
    var refreshKey by remember { mutableStateOf(0) }
    var participantCode by remember { mutableStateOf("") }
    var pendingCsv by remember { mutableStateOf("") }
    var exportStatus by remember { mutableStateOf("") }
    val store = remember(context, refreshKey) { ExperimentRecordStore(context) }
    val records = remember(refreshKey) { store.loadAll() }
    val preRecord = records.lastOrNull { it.labId == "PRE_TEST" }
    val postRecord = records.lastOrNull { it.labId == "POST_TEST" }
    val pre = store.getAssessmentScore("PRE_TEST") ?: preRecord?.observation?.substringAfter("score=")?.substringBefore("/")?.toIntOrNull()
    val post = store.getAssessmentScore("POST_TEST") ?: postRecord?.observation?.substringAfter("score=")?.substringBefore("/")?.toIntOrNull()
    val maxScore = store.getAssessmentMax("POST_TEST") ?: store.getAssessmentMax("PRE_TEST") ?: LearningAssessment.prePostItems.size
    val labIds = listOf(
        "LAB01_SIGNALS",
        "LAB02_SAMPLING",
        "LAB03_CONVOLUTION",
        "LAB04_DFT",
        "LAB05_FIR"
    )
    val completedLabs = labIds.associateWith { id ->
        store.isLabCompleted(id) || records.any { it.labId == id }
    }
    val labCount = completedLabs.values.count { it }
    val latestLabRecords = labIds.associateWith { id -> records.lastOrNull { it.labId == id } }
    val participantReady = participantCode.trim().matches(Regex("[A-Za-z0-9_-]{2,20}"))

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri == null) {
            exportStatus = context.getString(R.string.research_export_cancelled)
        } else {
            val success = runCatching {
                val stream = context.contentResolver.openOutputStream(uri)
                    ?: error("Unable to open export destination")
                stream.bufferedWriter(Charsets.UTF_8).use { writer ->
                    writer.write(pendingCsv)
                }
            }.isSuccess
            exportStatus = context.getString(
                if (success) R.string.research_export_success else R.string.research_export_failed
            )
        }
    }

    Column(
        Modifier.padding(horizontal = 16.dp, vertical = 12.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(stringResource(R.string.research_heading), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.research_intro), style = MaterialTheme.typography.bodyMedium)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.research_assessment), style = MaterialTheme.typography.titleMedium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.research_pre_test))
                    Text(pre?.let { "$it / $maxScore" } ?: stringResource(R.string.research_missing))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.research_post_test))
                    Text(post?.let { "$it / $maxScore" } ?: stringResource(R.string.research_missing))
                }
                if (pre != null && post != null) {
                    val max = maxScore.toDouble()
                    val gain = if (max - pre > 0) (post - pre) / (max - pre) else 0.0
                    Text(stringResource(R.string.research_gain_label), style = MaterialTheme.typography.labelLarge)
                    Text("${"%.3f".format(gain)}", style = MaterialTheme.typography.headlineMedium)
                } else {
                    Text(stringResource(R.string.research_gain_requirement))
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(stringResource(R.string.research_activity), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.research_lab_count, labCount))
                labIds.forEachIndexed { index, id ->
                    val duration = latestLabRecords[id]?.parameters?.get("durationSeconds")?.toLongOrNull()
                    val durationText = if (duration == null) "" else stringResource(
                        R.string.research_lab_duration, duration / 60, duration % 60
                    )
                    val completionMark = if (completedLabs[id] == true) "✓" else "—"
                    Text(stringResource(R.string.research_lab_status, index + 1, completionMark, durationText))
                }
                Text(stringResource(R.string.research_event_count, records.size))
                val preMark = if (preRecord != null || pre != null) "✓" else "—"
                val postMark = if (postRecord != null || post != null) "✓" else "—"
                Text(stringResource(R.string.research_test_records, preMark, postMark))
                Text(stringResource(R.string.research_local_data))
            }
        }

        Button(onClick = { refreshKey++ }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.research_refresh))
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.research_export_heading), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.research_code_instructions))
                OutlinedTextField(
                    value = participantCode,
                    onValueChange = {
                        participantCode = it.take(20)
                        exportStatus = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(stringResource(R.string.research_participant_code)) }
                )
                Text(if (participantReady) stringResource(R.string.research_code_ready) else stringResource(R.string.research_code_format))
                Button(
                    onClick = {
                        val code = participantCode.trim()
                        pendingCsv = buildResearchCsv(
                            participantCode = code,
                            pre = pre,
                            post = post,
                            maxScore = maxScore,
                            completedLabs = completedLabs,
                            records = records,
                            labIds = labIds
                        )
                        exportStatus = ""
                        exportLauncher.launch("DSP_Research_${code}.csv")
                    },
                    enabled = participantReady,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.research_export_csv))
                }
                if (exportStatus.isNotBlank()) Text(exportStatus)
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(stringResource(R.string.research_note_heading), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.research_export_contents))
            }
        }
    }
}

private fun buildResearchCsv(
    participantCode: String,
    pre: Int?,
    post: Int?,
    maxScore: Int,
    completedLabs: Map<String, Boolean>,
    records: List<ExperimentRecord>,
    labIds: List<String>
): String {
    val latestLabRecords = labIds.map { id -> records.lastOrNull { it.labId == id } }
    val gain = if (pre != null && post != null && maxScore - pre > 0) {
        (post - pre).toDouble() / (maxScore - pre).toDouble()
    } else null

    val header = mutableListOf(
        "ParticipantCode",
        "PreScore",
        "PostScore",
        "MaxScore",
        "NormalizedGain",
        "LabsCompleted"
    )
    val row = mutableListOf(
        participantCode,
        pre?.toString().orEmpty(),
        post?.toString().orEmpty(),
        maxScore.toString(),
        gain?.let { String.format(Locale.US, "%.3f", it) }.orEmpty(),
        completedLabs.values.count { it }.toString()
    )

    labIds.forEachIndexed { index, id ->
        val record = latestLabRecords[index]
        header += "Lab${index + 1}Completed"
        header += "Lab${index + 1}DurationSec"
        header += "Lab${index + 1}SubmittedAt"
        header += "Lab${index + 1}Reflection"
        row += if (completedLabs[id] == true) "1" else "0"
        row += record?.parameters?.get("durationSeconds").orEmpty()
        row += record?.timestamp?.toString().orEmpty()
        row += record?.observation.orEmpty()
    }

    return buildString {
        appendLine(header.joinToString(",") { csvCell(it) })
        appendLine(row.joinToString(",") { csvCell(it) })
    }
}

private fun csvCell(value: String): String {
    val escaped = value.replace("\"", "\"\"")
    return "\"$escaped\""
}
