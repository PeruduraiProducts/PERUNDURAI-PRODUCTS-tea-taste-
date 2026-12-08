package com.example.ui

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.StockAlertLog
import com.example.data.local.TeaInventoryItem
import java.text.DateFormat
import java.util.Date

@Composable
fun AlertsScreen(
    uiState: TeaCaddyUiState,
    onRequestNotificationPermission: () -> Unit,
    onToggleAutoNotifications: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onToggleFahrenheit: (Boolean) -> Unit,
    onRestockTea: (TeaInventoryItem, Int) -> Unit,
    onEditTea: (TeaInventoryItem) -> Unit,
    onAcknowledgeAlert: (Long) -> Unit,
    onClearAlertLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nearThresholdTeas = remember(uiState.teas) {
        uiState.teas.filter { !it.isLowStock && it.currentGrams <= it.minThresholdGrams + 10 }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Alerts & Preferences",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Configure low-stock threshold notifications, temperature units, and restock teas running low.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Notification & Temperature Preferences Card
        item {
            NotificationAndUnitCard(
                hasPermission = uiState.hasNotificationPermission,
                notificationsEnabled = uiState.preferences.lowStockNotificationsEnabled,
                useFahrenheit = uiState.preferences.useFahrenheit,
                onRequestPermission = onRequestNotificationPermission,
                onToggleNotifications = onToggleAutoNotifications,
                onSendTestNotification = onSendTestNotification,
                onToggleFahrenheit = onToggleFahrenheit
            )
        }

        // Below-Threshold Watchlist
        item {
            Text(
                text = "Below Minimum Threshold (${uiState.lowStockTeas.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (uiState.lowStockTeas.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "All tea varieties are above their minimum thresholds.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        } else {
            items(uiState.lowStockTeas, key = { "low_${it.id}" }) { item ->
                WatchlistCard(
                    item = item,
                    isBelow = true,
                    onRestock = { grams -> onRestockTea(item, grams) },
                    onEdit = { onEditTea(item) }
                )
            }
        }

        if (nearThresholdTeas.isNotEmpty()) {
            item {
                Text(
                    text = "Running Close (${nearThresholdTeas.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(nearThresholdTeas, key = { "near_${it.id}" }) { item ->
                WatchlistCard(
                    item = item,
                    isBelow = false,
                    onRestock = { grams -> onRestockTea(item, grams) },
                    onEdit = { onEditTea(item) }
                )
            }
        }

        // Triggered Alert Logs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notification History",
                    style = MaterialTheme.typography.titleLarge
                )
                if (uiState.alertLogs.isNotEmpty()) {
                    TextButton(
                        onClick = onClearAlertLogs,
                        modifier = Modifier.testTag("clear_alert_logs_button")
                    ) {
                        Text("Clear All")
                    }
                }
            }
        }

        if (uiState.alertLogs.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No low-stock notifications have been triggered yet. Alerts appear here whenever a tea drops below its minimum grams.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.alertLogs, key = { "log_${it.id}" }) { log ->
                AlertLogCard(
                    log = log,
                    onAcknowledge = { onAcknowledgeAlert(log.id) }
                )
            }
        }
    }
}

@Composable
private fun NotificationAndUnitCard(
    hasPermission: Boolean,
    notificationsEnabled: Boolean,
    useFahrenheit: Boolean,
    onRequestPermission: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onToggleFahrenheit: (Boolean) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (hasPermission && notificationsEnabled) {
                            Icons.Filled.NotificationsActive
                        } else {
                            Icons.Filled.NotificationsOff
                        },
                        contentDescription = null,
                        tint = if (hasPermission) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Column {
                        Text(
                            text = "Low-Stock Notifications",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (hasPermission) {
                                "Triggers automatically when stock drops below minimum"
                            } else {
                                "System notification permission required"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                    modifier = Modifier.testTag("auto_notifications_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!hasPermission) {
                    Button(
                        onClick = onRequestPermission,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("grant_notification_permission_button")
                    ) {
                        Text("Allow Alerts")
                    }
                }
                OutlinedButton(
                    onClick = onSendTestNotification,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("send_test_notification_button")
                ) {
                    Text("Send Test Notification")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Temperature Scale",
                    style = MaterialTheme.typography.titleSmall
                )
                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        selected = !useFahrenheit,
                        onClick = { onToggleFahrenheit(false) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("unit_celsius_button")
                    ) {
                        Text("°C")
                    }
                    SegmentedButton(
                        selected = useFahrenheit,
                        onClick = { onToggleFahrenheit(true) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("unit_fahrenheit_button")
                    ) {
                        Text("°F")
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchlistCard(
    item: TeaInventoryItem,
    isBelow: Boolean,
    onRestock: (Int) -> Unit,
    onEdit: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isBelow) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("watchlist_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(item.variety.accentColor)
                    )
                    Column {
                        Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${item.currentGrams}g left · min ${item.minThresholdGrams}g",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isBelow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isBelow) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = "Below minimum threshold",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { onRestock(25) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("restock_25_button_${item.id}")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("25g")
                }
                FilledTonalButton(
                    onClick = { onRestock(50) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("restock_50_button_${item.id}")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("50g")
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("edit_threshold_button_${item.id}")
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Threshold")
                }
            }
        }
    }
}

@Composable
private fun AlertLogCard(
    log: StockAlertLog,
    onAcknowledge: () -> Unit
) {
    val dateText = remember(log.triggeredAtMillis) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            .format(Date(log.triggeredAtMillis))
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alert_log_card_${log.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "${log.teaName} (${log.variety.shortLabel})",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Dropped to ${log.remainingGrams}g (min ${log.thresholdGrams}g) · $dateText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!log.acknowledged) {
                TextButton(
                    onClick = onAcknowledge,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Dismiss")
                }
            }
        }
    }
}
