package com.perpcorp.k53pass.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.perpcorp.k53pass.data.K53SignBank
import com.perpcorp.k53pass.ui.components.PassFailBadge
import com.perpcorp.k53pass.ui.components.RoadSignCanvas
import com.perpcorp.k53pass.viewmodel.PracticeResultSummary

@Composable
fun ScoreResultScreen(
    result: PracticeResultSummary,
    onRetake: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onDone()
    }

    var mistakesOnly by remember { mutableStateOf(false) }
    val reviewedItems = remember(result, mistakesOnly) {
        result.questions.mapIndexedNotNull { idx, q ->
            val selected = result.selectedAnswers[q.id]
            val isCorrect = selected == q.correctIndex
            if (mistakesOnly && isCorrect) null else Triple(idx + 1, q, selected)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Score Banner
                item {
                    val heroBg = if (result.overallPassed) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                    val heroFg = if (result.overallPassed) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onError
                    }

                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = heroBg,
                        contentColor = heroFg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${result.vehicleCode.title} • ${result.mode.label.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = heroFg.copy(alpha = 0.9f)
                                )
                                Surface(
                                    color = heroFg.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (result.overallPassed) "K53 PASS" else "NEEDS WORK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = heroFg,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = "${result.totalCorrect} / ${result.totalQuestions}",
                                style = MaterialTheme.typography.displaySmall,
                                color = heroFg
                            )

                            Text(
                                text = if (result.overallPassed) {
                                    "Well done! Every K53 section met its required pass mark."
                                } else {
                                    "Remember: every K53 section must pass independently. Review the missed sections below."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = heroFg.copy(alpha = 0.92f)
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                when {
                                    result.isSaving -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = heroFg,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (result.isSignedIn) "Syncing score to cloud..." else "Saving score on device...",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = heroFg
                                        )
                                    }
                                    result.savedToCloud -> {
                                        Icon(
                                            imageVector = Icons.Filled.CloudDone,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = heroFg
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Saved to your cloud history",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = heroFg
                                        )
                                    }
                                    result.savedLocally -> {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = heroFg
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (result.isSignedIn) {
                                                "Queued locally — will sync when online"
                                            } else {
                                                "Saved offline on this device"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = heroFg
                                        )
                                    }
                                    else -> {
                                        Icon(
                                            imageVector = Icons.Filled.CloudUpload,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = heroFg
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = result.saveError ?: "Saved for this session",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = heroFg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Independent Section Breakdown
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Section-by-Section Breakdown",
                                style = MaterialTheme.typography.titleLarge
                            )

                            result.sectionBreakdowns.forEach { sb ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = sb.section.title,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = "${sb.correct}/${sb.total} correct (pass ≥${sb.requiredPassMark}) • ${sb.mistakes} mistakes (max ${sb.allowedMistakes})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        PassFailBadge(
                                            passed = sb.passed,
                                            passedLabel = "PASS",
                                            failedLabel = "FAIL"
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (sb.correct.toFloat() / sb.total.coerceAtLeast(1)) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = if (sb.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Action buttons
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRetake,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("retake_test_button")
                        ) {
                            Icon(imageVector = Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Test")
                        }
                        Button(
                            onClick = onDone,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("finish_review_button")
                        ) {
                            Text("Back to Home")
                        }
                    }
                }

                // Answer Review Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Answer Review",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !mistakesOnly,
                                onClick = { mistakesOnly = false },
                                label = { Text("All (${result.totalQuestions})") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                            FilterChip(
                                selected = mistakesOnly,
                                onClick = { mistakesOnly = true },
                                label = { Text("Mistakes (${result.totalQuestions - result.totalCorrect})") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }

                if (reviewedItems.isEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "100% clean sheet! Zero mistakes on this test.",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(reviewedItems) { _, (num, question, selectedIdx) ->
                        val isCorrect = selectedIdx == question.correctIndex
                        val sign = K53SignBank.byId(question.signId)
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (isCorrect) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Q$num • ${question.section.shortTitle}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Error,
                                        contentDescription = if (isCorrect) "Correct" else "Incorrect",
                                        tint = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                if (sign != null) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        RoadSignCanvas(
                                            visualType = sign.visualType,
                                            contentDescription = sign.name,
                                            size = 88.dp
                                        )
                                    }
                                }

                                Text(
                                    text = question.prompt,
                                    style = MaterialTheme.typography.titleSmall
                                )

                                if (!isCorrect) {
                                    Text(
                                        text = "Your answer: ${selectedIdx?.let { question.options.getOrNull(it) } ?: "Skipped"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Text(
                                    text = "Correct: ${question.options[question.correctIndex]}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
