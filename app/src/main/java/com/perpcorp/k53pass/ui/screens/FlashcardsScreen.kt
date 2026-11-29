package com.perpcorp.k53pass.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.perpcorp.k53pass.data.K53SignBank
import com.perpcorp.k53pass.model.MasteryStatus
import com.perpcorp.k53pass.model.RoadSign
import com.perpcorp.k53pass.model.SignCategory
import com.perpcorp.k53pass.model.SignMastery
import com.perpcorp.k53pass.ui.components.PassFailBadge
import com.perpcorp.k53pass.ui.components.RoadSignCanvas

@Composable
fun FlashcardsScreen(
    masteryMap: Map<String, SignMastery>,
    onRecordReview: (RoadSign, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<SignCategory?>(null) }
    var needsReviewOnly by remember { mutableStateOf(false) }
    var showGridView by remember { mutableStateOf(false) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }

    val filteredSigns = remember(selectedCategory, needsReviewOnly, masteryMap) {
        K53SignBank.allSigns.filter { sign ->
            val matchesCat = selectedCategory == null || sign.category == selectedCategory
            val isMastered = masteryMap[sign.id]?.statusEnum() == MasteryStatus.MASTERED
            val matchesReview = !needsReviewOnly || !isMastered
            matchesCat && matchesReview
        }
    }

    val safeIndex = currentIndex.coerceIn(0, (filteredSigns.size - 1).coerceAtLeast(0))
    val currentSign = filteredSigns.getOrNull(safeIndex)
    val totalMastered = masteryMap.values.count { it.statusEnum() == MasteryStatus.MASTERED }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + View Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SARTSM ROAD SIGNS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Interactive Flashcards",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            IconButton(
                onClick = { showGridView = !showGridView },
                modifier = Modifier.testTag("flashcards_view_toggle")
            ) {
                Icon(
                    imageVector = if (showGridView) Icons.Filled.Style else Icons.Filled.GridView,
                    contentDescription = if (showGridView) "Switch to Deck View" else "Switch to Grid Reference"
                )
            }
        }

        // Mastery Progress Bar
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$totalMastered / ${K53SignBank.allSigns.size} signs mastered",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${((totalMastered * 100f) / K53SignBank.allSigns.size.coerceAtLeast(1)).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { (totalMastered.toFloat() / K53SignBank.allSigns.size.coerceAtLeast(1)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = {
                    selectedCategory = null
                    currentIndex = 0
                    flipped = false
                },
                label = { Text("All (${K53SignBank.allSigns.size})") },
                modifier = Modifier.minimumInteractiveComponentSize()
            )
            SignCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = {
                        selectedCategory = cat
                        currentIndex = 0
                        flipped = false
                    },
                    label = { Text(cat.shortLabel) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
            FilterChip(
                selected = needsReviewOnly,
                onClick = {
                    needsReviewOnly = !needsReviewOnly
                    currentIndex = 0
                    flipped = false
                },
                label = { Text("Needs Review") },
                modifier = Modifier.minimumInteractiveComponentSize()
            )
        }

        if (filteredSigns.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "All signs in this filter are mastered!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(onClick = { needsReviewOnly = false }) {
                            Text("Show All Signs")
                        }
                    }
                }
            }
        } else if (showGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredSigns, key = { it.id }) { sign ->
                    val isMastered = masteryMap[sign.id]?.statusEnum() == MasteryStatus.MASTERED
                    Card(
                        onClick = {
                            currentIndex = filteredSigns.indexOf(sign).coerceAtLeast(0)
                            flipped = false
                            showGridView = false
                        },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isMastered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RoadSignCanvas(
                                visualType = sign.visualType,
                                contentDescription = sign.name,
                                size = 76.dp
                            )
                            Text(
                                text = sign.sartsCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = sign.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        } else if (currentSign != null) {
            val isMastered = masteryMap[currentSign.id]?.statusEnum() == MasteryStatus.MASTERED
            val reviewCount = masteryMap[currentSign.id]?.reviewCount ?: 0

            // Deck counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Card ${safeIndex + 1} of ${filteredSigns.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PassFailBadge(
                    passed = isMastered,
                    passedLabel = "MASTERED ($reviewCount×)",
                    failedLabel = if (reviewCount > 0) "LEARNING ($reviewCount×)" else "NEW SIGN"
                )
            }

            // 3D Flip Card
            val rotation by animateFloatAsState(
                targetValue = if (flipped) 180f else 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "flashcard_flip"
            )
            val density = LocalDensity.current.density

            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clickable { flipped = !flipped }
                    .testTag("flashcard_flip_surface")
            ) {
                if (rotation <= 90f) {
                    // Front of Flashcard
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = currentSign.category.title.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        RoadSignCanvas(
                            visualType = currentSign.visualType,
                            contentDescription = "Road sign flashcard front",
                            size = 190.dp
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Flip,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tap card to reveal name & rule",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    // Back of Flashcard (counter-mirrored so text reads forward)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "CODE ${currentSign.sartsCode}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            RoadSignCanvas(
                                visualType = currentSign.visualType,
                                contentDescription = currentSign.name,
                                size = 56.dp
                            )
                        }

                        Text(
                            text = currentSign.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        Text(
                            text = "OFFICIAL MEANING",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = currentSign.meaning,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Text(
                            text = "REQUIRED DRIVER ACTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = currentSign.driverAction,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Mastery & Deck Navigation Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        currentIndex = if (safeIndex > 0) safeIndex - 1 else filteredSigns.lastIndex
                        flipped = false
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("flashcard_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous sign")
                }

                OutlinedButton(
                    onClick = {
                        onRecordReview(currentSign, false)
                        flipped = false
                        currentIndex = (safeIndex + 1) % filteredSigns.size
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("flashcard_review_again_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Review", maxLines = 1)
                }

                Button(
                    onClick = {
                        onRecordReview(currentSign, true)
                        flipped = false
                        currentIndex = (safeIndex + 1) % filteredSigns.size
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("flashcard_got_it_button")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Got It!", maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        currentIndex = (safeIndex + 1) % filteredSigns.size
                        flipped = false
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("flashcard_next_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next sign")
                }
            }
        }
    }
}
