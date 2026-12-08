package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TeaInventoryItem
import com.example.model.TeaVariety
import com.example.model.formatDuration
import com.example.model.formatTemperature

@Composable
fun PantryScreen(
    uiState: TeaCaddyUiState,
    isExpandedWidth: Boolean,
    onSearchChange: (String) -> Unit,
    onVarietyFilterSelect: (TeaVariety?) -> Unit,
    onToggleLowStockFilter: () -> Unit,
    onOpenAddTea: () -> Unit,
    onOpenEditTea: (TeaInventoryItem) -> Unit,
    onAdjustStock: (TeaInventoryItem, Int) -> Unit,
    onBrewTea: (TeaInventoryItem) -> Unit,
    onDeleteTea: (TeaInventoryItem) -> Unit,
    onLoadStarterPantry: () -> Unit,
    onOpenAlertsTab: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.teas.isEmpty()) {
        EmptyPantryView(
            hasNotificationPermission = uiState.hasNotificationPermission,
            onOpenAddTea = onOpenAddTea,
            onLoadStarterPantry = onLoadStarterPantry,
            onRequestNotificationPermission = onRequestNotificationPermission,
            modifier = modifier
        )
        return
    }

    val teas = uiState.filteredTeas
    val useFahrenheit = uiState.preferences.useFahrenheit

    if (isExpandedWidth) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(2) }) {
                PantryHeaderSection(
                    uiState = uiState,
                    onSearchChange = onSearchChange,
                    onVarietyFilterSelect = onVarietyFilterSelect,
                    onToggleLowStockFilter = onToggleLowStockFilter,
                    onOpenAlertsTab = onOpenAlertsTab,
                    onRequestNotificationPermission = onRequestNotificationPermission
                )
            }
            if (teas.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    NoMatchingTeasCard(
                        onResetFilters = {
                            onSearchChange("")
                            onVarietyFilterSelect(null)
                            if (uiState.showLowStockOnly) onToggleLowStockFilter()
                        }
                    )
                }
            } else {
                items(teas, key = { it.id }) { item ->
                    TeaInventoryCard(
                        item = item,
                        useFahrenheit = useFahrenheit,
                        onBrew = { onBrewTea(item) },
                        onEdit = { onOpenEditTea(item) },
                        onDeductCup = { onAdjustStock(item, -item.defaultServingGrams) },
                        onAddTenGrams = { onAdjustStock(item, 10) },
                        onDelete = { onDeleteTea(item) }
                    )
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = modifier.fillMaxSize()
        ) {
            item {
                PantryHeaderSection(
                    uiState = uiState,
                    onSearchChange = onSearchChange,
                    onVarietyFilterSelect = onVarietyFilterSelect,
                    onToggleLowStockFilter = onToggleLowStockFilter,
                    onOpenAlertsTab = onOpenAlertsTab,
                    onRequestNotificationPermission = onRequestNotificationPermission
                )
            }
            if (teas.isEmpty()) {
                item {
                    NoMatchingTeasCard(
                        onResetFilters = {
                            onSearchChange("")
                            onVarietyFilterSelect(null)
                            if (uiState.showLowStockOnly) onToggleLowStockFilter()
                        }
                    )
                }
            } else {
                items(teas, key = { it.id }) { item ->
                    TeaInventoryCard(
                        item = item,
                        useFahrenheit = useFahrenheit,
                        onBrew = { onBrewTea(item) },
                        onEdit = { onOpenEditTea(item) },
                        onDeductCup = { onAdjustStock(item, -item.defaultServingGrams) },
                        onAddTenGrams = { onAdjustStock(item, 10) },
                        onDelete = { onDeleteTea(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PantryHeaderSection(
    uiState: TeaCaddyUiState,
    onSearchChange: (String) -> Unit,
    onVarietyFilterSelect: (TeaVariety?) -> Unit,
    onToggleLowStockFilter: () -> Unit,
    onOpenAlertsTab: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Hero Banner Card with overlaid summary
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_tea_hero_banner),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x220E1D13),
                                    Color(0xD6122117)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Tea Leaf Caddy",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFFBF8F1)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroMetricPill("${uiState.teas.size} varieties")
                        HeroMetricPill("${uiState.totalGrams}g total")
                        if (uiState.lowStockTeas.isNotEmpty()) {
                            HeroMetricPill(
                                text = "${uiState.lowStockTeas.size} low stock",
                                highlight = true
                            )
                        }
                    }
                }
            }
        }

        // Permission prompt banner on API 33+ if not yet granted
        AnimatedVisibility(visible = !uiState.hasNotificationPermission) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "Enable notifications to receive low tea stock alerts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    TextButton(
                        onClick = onRequestNotificationPermission,
                        modifier = Modifier.testTag("banner_enable_notifications_button")
                    ) {
                        Text("Allow")
                    }
                }
            }
        }

        // Active Low-Stock Alert Strip
        AnimatedVisibility(visible = uiState.lowStockTeas.isNotEmpty()) {
            Surface(
                onClick = onOpenAlertsTab,
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("low_stock_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "Low stock warning",
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Column {
                            Text(
                                text = "${uiState.lowStockTeas.size} ${if (uiState.lowStockTeas.size == 1) "tea" else "teas"} below minimum threshold",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = uiState.lowStockTeas.joinToString(", ") { "${it.name} (${it.currentGrams}g)" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = "Restock",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search tea, variety, or origin...") },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pantry_search_input")
        )

        // Filter chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = uiState.showLowStockOnly,
                    onClick = onToggleLowStockFilter,
                    label = { Text("Low Stock (${uiState.lowStockTeas.size})") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("filter_low_stock_chip")
                )
            }
            items(TeaVariety.entries) { variety ->
                val count = uiState.teas.count { it.variety == variety }
                if (count > 0 || uiState.selectedVarietyFilter == variety) {
                    FilterChip(
                        selected = uiState.selectedVarietyFilter == variety,
                        onClick = { onVarietyFilterSelect(variety) },
                        label = { Text("${variety.shortLabel} ($count)") },
                        modifier = Modifier.testTag("filter_variety_${variety.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(text: String, highlight: Boolean = false) {
    Surface(
        color = if (highlight) Color(0xFFB33629) else Color(0x66FFFFFF),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TeaInventoryCard(
    item: TeaInventoryItem,
    useFahrenheit: Boolean,
    onBrew: () -> Unit,
    onEdit: () -> Unit,
    onDeductCup: () -> Unit,
    onAddTenGrams: () -> Unit,
    onDelete: () -> Unit
) {
    val isLow = item.isLowStock
    val threshold = item.minThresholdGrams.coerceAtLeast(1)
    val visualCeiling = (threshold * 3).coerceAtLeast(item.currentGrams).coerceAtLeast(1)
    val stockProgress = (item.currentGrams.toFloat() / visualCeiling.toFloat()).coerceIn(0f, 1f)

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isLow) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tea_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Variety dot + Name + Temp badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(item.variety.accentColor)
                        )
                        Text(
                            text = item.variety.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isLow) {
                            Surface(
                                color = MaterialTheme.colorScheme.error,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (item.isOutOfStock) "OUT OF STOCK" else "LOW STOCK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onError,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.origin.isNotBlank()) {
                        Text(
                            text = item.origin,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Suggested Brewing Temp Pill
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Thermostat,
                                contentDescription = "Suggested brewing temperature",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = formatTemperature(item.effectiveTempC, useFahrenheit),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = formatDuration(item.effectiveSteepSeconds),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Stock level & minimum threshold bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${item.currentGrams}g remaining",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Min threshold: ${item.minThresholdGrams}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { stockProgress },
                    color = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )
            }

            if (item.notes.isNotBlank()) {
                Text(
                    text = item.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Action row (48dp touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBrew,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("brew_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalCafe,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Brew")
                }

                FilledTonalButton(
                    onClick = onDeductCup,
                    enabled = item.currentGrams > 0,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("deduct_cup_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text("${item.defaultServingGrams}g")
                }

                OutlinedButton(
                    onClick = onAddTenGrams,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_stock_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("10g")
                }

                Spacer(Modifier.weight(1f))

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("edit_tea_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit ${item.name}"
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_tea_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete ${item.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyPantryView(
    hasNotificationPermission: Boolean,
    onOpenAddTea: () -> Unit,
    onLoadStarterPantry: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_caddy),
            contentDescription = stringResource(R.string.cd_empty_caddy),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(210.dp)
                .clip(MaterialTheme.shapes.large)
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.empty_pantry_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_pantry_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onOpenAddTea,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("empty_add_tea_button")
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_add_tea))
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onLoadStarterPantry,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("load_starter_pantry_button")
        ) {
            Text(stringResource(R.string.action_load_starter))
        }
        if (!hasNotificationPermission) {
            Spacer(Modifier.height(12.dp))
            TextButton(
                onClick = onRequestNotificationPermission,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                modifier = Modifier.testTag("empty_enable_notifications_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Enable low-stock notifications")
            }
        }
    }
}

@Composable
private fun NoMatchingTeasCard(onResetFilters: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "No matching teas in your caddy",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Try clearing your search or variety filter.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onResetFilters,
                modifier = Modifier.testTag("reset_filters_button")
            ) {
                Text("Reset Filters")
            }
        }
    }
}
