package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TeaInventoryItem
import com.example.model.TeaVariety
import com.example.model.formatCountdown
import com.example.model.formatDuration
import com.example.model.formatTemperature
import com.example.model.formatTemperatureRange

@Composable
fun BrewGuideScreen(
    uiState: TeaCaddyUiState,
    timerState: BrewTimerState,
    onSelectTea: (TeaInventoryItem) -> Unit,
    onSelectVariety: (TeaVariety) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onAdjustTimerSeconds: (Int) -> Unit,
    onCompleteBrewAndDeduct: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useFahrenheit = uiState.preferences.useFahrenheit
    val selectedTea = uiState.teas.firstOrNull { it.id == timerState.selectedTeaId }
    val variety = selectedTea?.variety ?: timerState.selectedVariety

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Brew Temperature Guide",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Select a tea from your pantry or pick a variety for tailored water temperature and steep timing.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.teas.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Your Pantry Teas",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.teas, key = { it.id }) { tea ->
                            FilterChip(
                                selected = tea.id == timerState.selectedTeaId,
                                onClick = { onSelectTea(tea) },
                                label = { Text("${tea.name} (${tea.currentGrams}g)") },
                                modifier = Modifier.testTag("guide_pantry_chip_${tea.id}")
                            )
                        }
                    }
                }
            }
        }

        item {
            BrewStudioCard(
                selectedTea = selectedTea,
                variety = variety,
                timerState = timerState,
                useFahrenheit = useFahrenheit,
                onToggleTimer = onToggleTimer,
                onResetTimer = onResetTimer,
                onAdjustTimerSeconds = onAdjustTimerSeconds,
                onCompleteBrewAndDeduct = onCompleteBrewAndDeduct
            )
        }

        item {
            Text(
                text = "Temperature & Steep Reference",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(TeaVariety.entries) { entry ->
            VarietyReferenceCard(
                variety = entry,
                isSelected = selectedTea == null && timerState.selectedVariety == entry,
                useFahrenheit = useFahrenheit,
                onSelect = { onSelectVariety(entry) }
            )
        }
    }
}

@Composable
private fun BrewStudioCard(
    selectedTea: TeaInventoryItem?,
    variety: TeaVariety,
    timerState: BrewTimerState,
    useFahrenheit: Boolean,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onAdjustTimerSeconds: (Int) -> Unit,
    onCompleteBrewAndDeduct: () -> Unit
) {
    val progress = if (timerState.totalSeconds > 0) {
        1f - (timerState.remainingSeconds.toFloat() / timerState.totalSeconds.toFloat())
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "steep_progress"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val arcColor = if (timerState.isCompleted) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(variety.accentColor)
                        )
                        Text(
                            text = variety.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = selectedTea?.name ?: "Variety Guide: ${variety.displayName}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                // Target Temp Highlight
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Thermostat,
                                contentDescription = "Recommended water temperature",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = formatTemperature(timerState.targetTempC, useFahrenheit),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Text(
                            text = "Ideal ${
                                formatTemperatureRange(
                                    variety.tempMinC,
                                    variety.tempMaxC,
                                    useFahrenheit
                                )
                            }",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Circular Steep Timer
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(176.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 12.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = arcColor,
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatCountdown(timerState.remainingSeconds),
                            style = MaterialTheme.typography.displaySmall,
                            modifier = Modifier.testTag("timer_countdown_text")
                        )
                        Text(
                            text = when {
                                timerState.isCompleted -> "Ready to pour"
                                timerState.isRunning -> "Steeping..."
                                else -> "Target ${formatDuration(timerState.totalSeconds)}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (timerState.isCompleted) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            // Timer controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { onAdjustTimerSeconds(-15) },
                    enabled = !timerState.isRunning,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("-15s")
                }

                Button(
                    onClick = onToggleTimer,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("timer_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (timerState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            timerState.isRunning -> "Pause"
                            timerState.isCompleted -> "Restart"
                            else -> "Start Steep"
                        }
                    )
                }

                OutlinedButton(
                    onClick = onResetTimer,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("timer_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = "Reset timer"
                    )
                }

                TextButton(
                    onClick = { onAdjustTimerSeconds(15) },
                    enabled = !timerState.isRunning,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("+15s")
                }
            }

            // Parameters summary
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BrewMetric("Leaf Dose", "${timerState.servingGrams}g / 150 ml")
                        BrewMetric("Infusions", "Up to ${variety.maxInfusions}x")
                        BrewMetric(
                            "Steep Window",
                            "${formatDuration(variety.steepSecondsMin)}–${formatDuration(variety.steepSecondsMax)}"
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp)
                        )
                        Text(
                            text = variety.waterNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (selectedTea != null) {
                Button(
                    onClick = onCompleteBrewAndDeduct,
                    enabled = selectedTea.currentGrams > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("complete_brew_deduct_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalCafe,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (selectedTea.currentGrams > 0) {
                            "Log Brew & Deduct ${timerState.servingGrams}g (${selectedTea.currentGrams}g left)"
                        } else {
                            "Out of Stock — Restock to Brew"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun BrewMetric(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
private fun VarietyReferenceCard(
    variety: TeaVariety,
    isSelected: Boolean,
    useFahrenheit: Boolean,
    onSelect: () -> Unit
) {
    Card(
        onClick = onSelect,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("variety_guide_card_${variety.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(variety.accentColor)
                    )
                    Text(
                        text = variety.displayName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(
                        text = formatTemperatureRange(variety.tempMinC, variety.tempMaxC, useFahrenheit),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "Steep ${formatDuration(variety.steepSecondsMin)}–${formatDuration(variety.steepSecondsMax)} · ${variety.leafGramsPer150ml}g / 150 ml · ${variety.maxInfusions} infusions",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = variety.tastingNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
