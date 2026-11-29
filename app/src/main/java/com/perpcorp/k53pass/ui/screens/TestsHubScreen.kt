package com.perpcorp.k53pass.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.perpcorp.k53pass.model.K53Section
import com.perpcorp.k53pass.model.VehicleCode
import com.perpcorp.k53pass.ui.components.VehicleCodeSelector

@Composable
fun TestsHubScreen(
    selectedCode: VehicleCode,
    onSelectCode: (VehicleCode) -> Unit,
    onStartMockExam: (VehicleCode) -> Unit,
    onStartQuickQuiz: (VehicleCode, K53Section) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "PRACTICE & EXAMS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "K53 Test Centre",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Every session draws freshly shuffled questions and options.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            VehicleCodeSelector(
                selectedCode = selectedCode,
                onSelectCode = onSelectCode
            )
        }

        // Full 68-question exam card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Official 68-Question Mock Exam",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Simulates the DLTC test environment with a 60-minute countdown timer, question navigator, flag-for-review, and section-by-section scoring.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PassThresholdRow("1. Rules of the Road", "22 / 30 min (max 8 mistakes)")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            PassThresholdRow("2. Road Signs & Markings", "23 / 30 min (max 7 mistakes)")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            PassThresholdRow("3. ${selectedCode.title} Controls", "6 / 8 min (max 2 mistakes)")
                        }
                    }

                    Button(
                        onClick = { onStartMockExam(selectedCode) },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("hub_start_mock_exam")
                    ) {
                        Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Begin ${selectedCode.title} Mock Exam",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        // Quick Section Drills
        item {
            Text(
                text = "Quick Section Quizzes",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TopicDrillCard(
                    title = "Rules of the Road Drill",
                    questionCount = "12 Questions • Instant Answer Check",
                    description = "Speed limits, following distances, 4-way stops, overtaking, parking laws & alcohol limits.",
                    icon = Icons.Filled.Gavel,
                    testTag = "hub_quiz_rules",
                    onStart = { onStartQuickQuiz(selectedCode, K53Section.RULES) }
                )
                TopicDrillCard(
                    title = "Road Signs & Markings Drill",
                    questionCount = "12 Visual Questions • Instant Answer Check",
                    description = "Regulatory commands, warning hazards, temporary yellow overrides, road lines & signals.",
                    icon = Icons.Filled.Traffic,
                    testTag = "hub_quiz_signs",
                    onStart = { onStartQuickQuiz(selectedCode, K53Section.SIGNS) }
                )
                TopicDrillCard(
                    title = "${selectedCode.title} Vehicle Controls Drill",
                    questionCount = "8 ${selectedCode.shortLabel} Questions • Instant Answer Check",
                    description = selectedCode.description,
                    icon = Icons.Filled.DirectionsCar,
                    testTag = "hub_quiz_controls",
                    onStart = { onStartQuickQuiz(selectedCode, K53Section.CONTROLS) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun PassThresholdRow(section: String, threshold: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = section, style = MaterialTheme.typography.titleSmall)
        }
        Text(
            text = threshold,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TopicDrillCard(
    title: String,
    questionCount: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onStart: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = questionCount,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag(testTag)
            ) {
                Text("Start Quick Quiz")
            }
        }
    }
}
