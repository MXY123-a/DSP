package com.zichun2000.dsplab.lab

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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zichun2000.dsplab.R

@Composable
fun StudyScreen() {
    val context = LocalContext.current
    val store = remember(context) { ExperimentRecordStore(context) }
    val savedPre = store.getAssessmentScore("PRE_TEST")
    val savedPost = store.getAssessmentScore("POST_TEST")
    val records = store.loadAll()
    val labIds = listOf(
        "LAB01_SIGNALS",
        "LAB02_SAMPLING",
        "LAB03_CONVOLUTION",
        "LAB04_DFT",
        "LAB05_FIR"
    )
    val completedLabCount = labIds.count { id ->
        store.isLabCompleted(id) || records.any { it.labId == id }
    }
    val allLabsCompleted = completedLabCount == labIds.size

    var stage by rememberSaveable {
        mutableIntStateOf(
            when {
                savedPost != null -> 2
                savedPre != null -> 1
                else -> 0
            }
        )
    }
    var preScore by rememberSaveable { mutableIntStateOf(savedPre ?: -1) }
    var postScore by rememberSaveable { mutableIntStateOf(savedPost ?: -1) }
    var postSubmitted by rememberSaveable { mutableIntStateOf(if (savedPost != null) 1 else 0) }
    var preSaveFailed by rememberSaveable { mutableIntStateOf(0) }
    var postSaveFailed by rememberSaveable { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<String, Int>() }

    val items = if (stage == 2) LearningAssessment.postItems else LearningAssessment.preItems
    val score = LearningAssessment.score(items, answers)
    val answered = answers.size

    Column(
        Modifier.padding(horizontal = 16.dp, vertical = 12.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(stringResource(R.string.study_title), style = MaterialTheme.typography.headlineSmall)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    when (stage) {
                        0 -> stringResource(R.string.study_pre_heading)
                        1 -> stringResource(R.string.study_activity_heading)
                        else -> stringResource(R.string.study_post_heading)
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    when (stage) {
                        0 -> stringResource(R.string.study_pre_description)
                        1 -> stringResource(R.string.study_activity_description)
                        else -> stringResource(R.string.study_post_description)
                    }
                )
                if (stage == 0 || stage == 2) {
                    Text(stringResource(R.string.study_parallel_tests))
                }
            }
        }

        if (stage == 1) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(stringResource(R.string.study_path_heading), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.study_path_signals))
                    Text(stringResource(R.string.study_path_sampling))
                    Text(stringResource(R.string.study_path_convolution))
                    Text(stringResource(R.string.study_path_dft))
                    Text(stringResource(R.string.study_path_filter))
                    Text(stringResource(R.string.study_path_completed, completedLabCount, labIds.size))
                    Text(stringResource(R.string.study_path_requirement))
                }
            }
            Button(
                onClick = {
                    stage = 2
                    answers.clear()
                    postSubmitted = 0
                    postSaveFailed = 0
                },
                enabled = allLabsCompleted,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.study_start_post))
            }
            if (!allLabsCompleted) {
                Text(stringResource(R.string.study_post_locked))
            }
        } else if (postSubmitted == 1) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(stringResource(R.string.study_post_submitted), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.study_post_score, postScore, LearningAssessment.postItems.size))
                    if (preScore >= 0) {
                        val max = LearningAssessment.postItems.size.toDouble()
                        val gain = if (max - preScore > 0) (postScore - preScore) / (max - preScore) else 0.0
                        Text(stringResource(R.string.study_gain_value, gain))
                    }
                    Text(stringResource(R.string.study_post_saved))
                }
            }
        } else {
            items.forEachIndexed { number, item ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(stringResource(R.string.study_question_number, number + 1), style = MaterialTheme.typography.labelLarge)
                        Text(item.question, style = MaterialTheme.typography.titleMedium)
                        item.options.forEachIndexed { index, option ->
                            Row(Modifier.fillMaxWidth()) {
                                RadioButton(
                                    selected = answers[item.id] == index,
                                    onClick = { answers[item.id] = index }
                                )
                                Text(option, Modifier.padding(top = 12.dp))
                            }
                        }
                    }
                }
            }

            Text(stringResource(R.string.study_answered, answered, items.size), style = MaterialTheme.typography.titleMedium)
            Button(
                onClick = {
                    if (answered < items.size) return@Button
                    if (stage == 0) {
                        val saved = store.saveAssessment("PRE_TEST", score, items.size)
                        preSaveFailed = if (saved) 0 else 1
                        if (saved) {
                            preScore = score
                            answers.clear()
                            stage = 1
                        }
                    } else {
                        postScore = score
                        postSaveFailed = if (store.saveAssessment("POST_TEST", score, items.size)) 0 else 1
                        if (postSaveFailed == 0) postSubmitted = 1
                    }
                },
                enabled = answered == items.size,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (stage == 0) stringResource(R.string.study_submit_pre) else stringResource(R.string.study_submit_post))
            }
            if (answered < items.size) Text(stringResource(R.string.study_all_required, items.size))
            if (preSaveFailed == 1) Text(stringResource(R.string.study_pre_save_failed))
            if (postSaveFailed == 1) Text(stringResource(R.string.study_post_save_failed))
        }
    }
}
