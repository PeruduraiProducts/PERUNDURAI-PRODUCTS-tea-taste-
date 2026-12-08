package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R

@Composable
fun TeaCaddyApp(viewModel: TeaCaddyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val timerState by viewModel.brewTimer.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var lastEventIsAlert by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshNotificationPermission()
        if (granted) {
            viewModel.setLowStockNotificationsEnabled(true)
        }
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.refreshNotificationPermission()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    lastEventIsAlert = event.isAlert
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    BackHandler(enabled = uiState.currentDestination != AppDestination.PANTRY) {
        viewModel.navigateTo(AppDestination.PANTRY)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp
        val alertBadgeCount = uiState.lowStockTeas.size

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (lastEventIsAlert) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.inverseSurface
                        },
                        contentColor = if (lastEventIsAlert) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.inverseOnSurface
                        }
                    )
                }
            },
            floatingActionButton = {
                if (uiState.currentDestination == AppDestination.PANTRY && uiState.teas.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.openAddEditor() },
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.action_add_tea)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_tea")
                    )
                }
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        AppDestination.entries.forEach { destination ->
                            val selected = uiState.currentDestination == destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(destination) },
                                icon = {
                                    DestinationIcon(
                                        destination = destination,
                                        selected = selected,
                                        badgeCount = if (destination == AppDestination.ALERTS) alertBadgeCount else 0
                                    )
                                },
                                label = { Text(destination.label) },
                                modifier = Modifier.testTag("nav_${destination.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        AppDestination.entries.forEach { destination ->
                            val selected = uiState.currentDestination == destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(destination) },
                                icon = {
                                    DestinationIcon(
                                        destination = destination,
                                        selected = selected,
                                        badgeCount = if (destination == AppDestination.ALERTS) alertBadgeCount else 0
                                    )
                                },
                                label = { Text(destination.label) },
                                modifier = Modifier.testTag("rail_${destination.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxSize()
                    ) {
                        when (uiState.currentDestination) {
                            AppDestination.PANTRY -> PantryScreen(
                                uiState = uiState,
                                isExpandedWidth = isExpanded,
                                onSearchChange = viewModel::updateSearchQuery,
                                onVarietyFilterSelect = viewModel::selectVarietyFilter,
                                onToggleLowStockFilter = { viewModel.toggleLowStockOnly() },
                                onOpenAddTea = viewModel::openAddEditor,
                                onOpenEditTea = viewModel::openEditEditor,
                                onAdjustStock = viewModel::adjustStock,
                                onBrewTea = viewModel::startBrewSetupForTea,
                                onDeleteTea = viewModel::deleteTea,
                                onLoadStarterPantry = viewModel::loadStarterPantry,
                                onOpenAlertsTab = { viewModel.navigateTo(AppDestination.ALERTS) },
                                onRequestNotificationPermission = requestNotificationPermission
                            )

                            AppDestination.BREW_GUIDE -> BrewGuideScreen(
                                uiState = uiState,
                                timerState = timerState,
                                onSelectTea = viewModel::startBrewSetupForTea,
                                onSelectVariety = viewModel::selectGuideVariety,
                                onToggleTimer = viewModel::toggleTimerRunning,
                                onResetTimer = viewModel::resetTimer,
                                onAdjustTimerSeconds = viewModel::adjustTimerDuration,
                                onCompleteBrewAndDeduct = viewModel::completeBrewAndDeduct
                            )

                            AppDestination.ALERTS -> AlertsScreen(
                                uiState = uiState,
                                onRequestNotificationPermission = requestNotificationPermission,
                                onToggleAutoNotifications = viewModel::setLowStockNotificationsEnabled,
                                onSendTestNotification = viewModel::sendTestNotification,
                                onToggleFahrenheit = viewModel::setUseFahrenheit,
                                onRestockTea = viewModel::restockTea,
                                onEditTea = viewModel::openEditEditor,
                                onAcknowledgeAlert = viewModel::acknowledgeAlert,
                                onClearAlertLogs = viewModel::clearAlertLogs
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isEditorOpen) {
        TeaEditorSheet(
            existingTea = uiState.editingTea,
            useFahrenheit = uiState.preferences.useFahrenheit,
            onDismiss = viewModel::closeEditor,
            onSave = viewModel::saveTea
        )
    }
}

@Composable
private fun DestinationIcon(
    destination: AppDestination,
    selected: Boolean,
    badgeCount: Int
) {
    val icon = when (destination) {
        AppDestination.PANTRY -> if (selected) Icons.Filled.Inventory2 else Icons.Outlined.Inventory2
        AppDestination.BREW_GUIDE -> if (selected) Icons.Filled.LocalCafe else Icons.Outlined.LocalCafe
        AppDestination.ALERTS -> if (selected) Icons.Filled.Notifications else Icons.Outlined.Notifications
    }

    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge { Text(badgeCount.toString()) }
            }
        ) {
            Icon(imageVector = icon, contentDescription = destination.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = destination.label)
    }
}
