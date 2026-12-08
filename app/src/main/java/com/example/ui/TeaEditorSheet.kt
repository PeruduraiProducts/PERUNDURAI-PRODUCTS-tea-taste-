package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.TeaInventoryItem
import com.example.model.TeaVariety
import com.example.model.celsiusToFahrenheit
import com.example.model.formatDuration
import com.example.model.formatTemperature
import com.example.model.formatTemperatureRange
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TeaEditorSheet(
    existingTea: TeaInventoryItem?,
    useFahrenheit: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        name: String,
        variety: TeaVariety,
        origin: String,
        currentGrams: Int,
        minThresholdGrams: Int,
        customTempC: Int?,
        customSteepSeconds: Int?,
        defaultServingGrams: Int,
        notes: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    BackHandler(onBack = onDismiss)

    var name by remember(existingTea) { mutableStateOf(existingTea?.name ?: "") }
    var selectedVariety by remember(existingTea) {
        mutableStateOf(existingTea?.variety ?: TeaVariety.GREEN)
    }
    var origin by remember(existingTea) { mutableStateOf(existingTea?.origin ?: "") }
    var currentGramsText by remember(existingTea) {
        mutableStateOf((existingTea?.currentGrams ?: 50).toString())
    }
    var minThresholdText by remember(existingTea) {
        mutableStateOf((existingTea?.minThresholdGrams ?: 20).toString())
    }
    var servingGramsText by remember(existingTea) {
        mutableStateOf((existingTea?.defaultServingGrams ?: 3).toString())
    }
    var useCustomTemp by remember(existingTea) {
        mutableStateOf(existingTea?.customTempC != null)
    }
    var customTempText by remember(existingTea) {
        val initialC = existingTea?.customTempC ?: (existingTea?.variety ?: TeaVariety.GREEN).recommendedTempC
        val displayed = if (useFahrenheit) celsiusToFahrenheit(initialC) else initialC
        mutableStateOf(displayed.toString())
    }
    var notes by remember(existingTea) { mutableStateOf(existingTea?.notes ?: "") }
    var nameError by remember { mutableStateOf(false) }

    val parsedCurrent = currentGramsText.toIntOrNull() ?: 0
    val parsedThreshold = minThresholdText.toIntOrNull() ?: 0
    val willBeLowStock = parsedCurrent < parsedThreshold

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (existingTea == null) "Add Tea Leaf to Caddy" else "Edit Tea Leaf",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (it.isNotBlank()) nameError = false
                },
                label = { Text("Tea Name *") },
                placeholder = { Text("e.g. Uji Ceremonial Sencha") },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("Please enter a tea name") }
                } else null,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tea_name_input")
            )

            Text(
                text = "Tea Variety (sets brewing temperature)",
                style = MaterialTheme.typography.titleSmall
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeaVariety.entries.forEach { variety ->
                    val selected = variety == selectedVariety
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedVariety = variety
                            if (!useCustomTemp) {
                                val tempVal = if (useFahrenheit) {
                                    celsiusToFahrenheit(variety.recommendedTempC)
                                } else {
                                    variety.recommendedTempC
                                }
                                customTempText = tempVal.toString()
                            }
                        },
                        label = { Text(variety.shortLabel) },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(variety.accentColor)
                                )
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("variety_chip_${variety.name.lowercase()}")
                    )
                }
            }

            // Live suggested brewing profile preview card
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Suggested Brew Profile · ${selectedVariety.displayName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Thermostat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${formatTemperature(selectedVariety.recommendedTempC, useFahrenheit)} (${
                                    formatTemperatureRange(
                                        selectedVariety.tempMinC,
                                        selectedVariety.tempMaxC,
                                        useFahrenheit
                                    )
                                })",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = formatDuration(selectedVariety.recommendedSteepSeconds),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Text(
                        text = selectedVariety.waterNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = currentGramsText,
                    onValueChange = { input ->
                        currentGramsText = input.filter { it.isDigit() }.take(5)
                    },
                    label = { Text("Current Stock (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("current_grams_input")
                )
                OutlinedTextField(
                    value = minThresholdText,
                    onValueChange = { input ->
                        minThresholdText = input.filter { it.isDigit() }.take(5)
                    },
                    label = { Text("Min Alert (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("min_threshold_input")
                )
            }

            if (willBeLowStock) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Current stock (${parsedCurrent}g) is below your ${parsedThreshold}g minimum — saving will trigger a low-stock notification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = origin,
                    onValueChange = { origin = it },
                    label = { Text("Origin / Estate") },
                    placeholder = { Text("e.g. Nantou, Taiwan") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("origin_input")
                )
                OutlinedTextField(
                    value = servingGramsText,
                    onValueChange = { input ->
                        servingGramsText = input.filter { it.isDigit() }.take(2)
                    },
                    label = { Text("Cup Dose (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("serving_grams_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Override Suggested Temp",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Customize temperature for this specific harvest",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = useCustomTemp,
                    onCheckedChange = { checked ->
                        useCustomTemp = checked
                        if (checked && customTempText.isBlank()) {
                            val defaultVal = if (useFahrenheit) {
                                celsiusToFahrenheit(selectedVariety.recommendedTempC)
                            } else {
                                selectedVariety.recommendedTempC
                            }
                            customTempText = defaultVal.toString()
                        }
                    },
                    modifier = Modifier.testTag("custom_temp_switch")
                )
            }

            if (useCustomTemp) {
                OutlinedTextField(
                    value = customTempText,
                    onValueChange = { input ->
                        customTempText = input.filter { it.isDigit() }.take(3)
                    },
                    label = { Text(if (useFahrenheit) "Custom Water Temp (°F)" else "Custom Water Temp (°C)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_temp_input")
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Tasting & Brew Notes") },
                placeholder = { Text("Optional aroma, vendor, or vessel notes") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notes_input")
            )

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cancel_tea_button")
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            nameError = true
                            return@Button
                        }
                        val resolvedCustomTempC = if (useCustomTemp) {
                            val raw = customTempText.toIntOrNull()
                            if (raw != null) {
                                if (useFahrenheit) {
                                    (((raw - 32) * 5.0 / 9.0).roundToInt()).coerceIn(50, 100)
                                } else {
                                    raw.coerceIn(50, 100)
                                }
                            } else null
                        } else null

                        onSave(
                            existingTea?.id ?: 0L,
                            name,
                            selectedVariety,
                            origin,
                            currentGramsText.toIntOrNull() ?: 0,
                            minThresholdText.toIntOrNull() ?: 15,
                            resolvedCustomTempC,
                            existingTea?.customSteepSeconds,
                            servingGramsText.toIntOrNull()?.coerceIn(1, 30) ?: 3,
                            notes
                        )
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("save_tea_button")
                ) {
                    Text(
                        text = if (existingTea == null) "Save to Caddy" else "Save Changes",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
