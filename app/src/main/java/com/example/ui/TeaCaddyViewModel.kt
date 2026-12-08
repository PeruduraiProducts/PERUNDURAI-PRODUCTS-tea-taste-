package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.StockAlertLog
import com.example.data.local.StockUpdateResult
import com.example.data.local.TeaInventoryItem
import com.example.data.local.TeaInventoryRepository
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.model.TeaVariety
import com.example.notifications.LowStockNotifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination(val label: String) {
    PANTRY("Pantry"),
    BREW_GUIDE("Brew Guide"),
    ALERTS("Alerts")
}

data class BrewTimerState(
    val selectedTeaId: Long? = null,
    val selectedVariety: TeaVariety = TeaVariety.GREEN,
    val targetTempC: Int = TeaVariety.GREEN.recommendedTempC,
    val totalSeconds: Int = TeaVariety.GREEN.recommendedSteepSeconds,
    val remainingSeconds: Int = TeaVariety.GREEN.recommendedSteepSeconds,
    val servingGrams: Int = 3,
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false
)

data class TeaCaddyUiState(
    val teas: List<TeaInventoryItem> = emptyList(),
    val lowStockTeas: List<TeaInventoryItem> = emptyList(),
    val alertLogs: List<StockAlertLog> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val searchQuery: String = "",
    val selectedVarietyFilter: TeaVariety? = null,
    val showLowStockOnly: Boolean = false,
    val currentDestination: AppDestination = AppDestination.PANTRY,
    val editingTea: TeaInventoryItem? = null,
    val isEditorOpen: Boolean = false,
    val hasNotificationPermission: Boolean = true
) {
    val filteredTeas: List<TeaInventoryItem>
        get() = teas.filter { item ->
            val matchesQuery = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.origin.contains(searchQuery, ignoreCase = true) ||
                item.variety.displayName.contains(searchQuery, ignoreCase = true)
            val matchesVariety = selectedVarietyFilter == null || item.variety == selectedVarietyFilter
            val matchesLowStock = !showLowStockOnly || item.isLowStock
            matchesQuery && matchesVariety && matchesLowStock
        }

    val totalGrams: Int
        get() = teas.sumOf { it.currentGrams }

    val unacknowledgedAlertCount: Int
        get() = alertLogs.count { !it.acknowledged }
}

sealed interface UiEvent {
    data class ShowMessage(val message: String, val isAlert: Boolean = false) : UiEvent
}

class TeaCaddyViewModel(
    private val repository: TeaInventoryRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val notifier: LowStockNotifier
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedVarietyFilter = MutableStateFlow<TeaVariety?>(null)
    private val showLowStockOnly = MutableStateFlow(false)
    private val currentDestination = MutableStateFlow(AppDestination.PANTRY)
    private val editingTea = MutableStateFlow<TeaInventoryItem?>(null)
    private val isEditorOpen = MutableStateFlow(false)
    private val hasNotificationPermission = MutableStateFlow(notifier.hasPermission())

    private val _brewTimer = MutableStateFlow(BrewTimerState())
    val brewTimer: StateFlow<BrewTimerState> = _brewTimer.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var timerJob: Job? = null

    private data class FilterSlice(
        val query: String,
        val variety: TeaVariety?,
        val lowStockOnly: Boolean,
        val destination: AppDestination
    )

    private data class EditorSlice(
        val editingTea: TeaInventoryItem?,
        val isEditorOpen: Boolean,
        val hasPermission: Boolean
    )

    private val filterFlow = combine(
        searchQuery,
        selectedVarietyFilter,
        showLowStockOnly,
        currentDestination
    ) { query, variety, lowOnly, dest ->
        FilterSlice(query, variety, lowOnly, dest)
    }

    private val editorFlow = combine(
        editingTea,
        isEditorOpen,
        hasNotificationPermission
    ) { tea, open, perm ->
        EditorSlice(tea, open, perm)
    }

    val uiState: StateFlow<TeaCaddyUiState> = combine(
        repository.observeAllTeas(),
        repository.observeLowStockTeas(),
        repository.observeAlertLogs(),
        preferencesRepository.preferences,
        filterFlow,
        editorFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allTeas = values[0] as List<TeaInventoryItem>
        @Suppress("UNCHECKED_CAST")
        val lowStock = values[1] as List<TeaInventoryItem>
        @Suppress("UNCHECKED_CAST")
        val logs = values[2] as List<StockAlertLog>
        val prefs = values[3] as UserPreferences
        val filters = values[4] as FilterSlice
        val editor = values[5] as EditorSlice

        TeaCaddyUiState(
            teas = allTeas,
            lowStockTeas = lowStock,
            alertLogs = logs,
            preferences = prefs,
            searchQuery = filters.query,
            selectedVarietyFilter = filters.variety,
            showLowStockOnly = filters.lowStockOnly,
            currentDestination = filters.destination,
            editingTea = editor.editingTea,
            isEditorOpen = editor.isEditorOpen,
            hasNotificationPermission = editor.hasPermission
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = TeaCaddyUiState(hasNotificationPermission = notifier.hasPermission())
    )

    fun refreshNotificationPermission() {
        hasNotificationPermission.value = notifier.hasPermission()
    }

    fun navigateTo(destination: AppDestination) {
        currentDestination.value = destination
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectVarietyFilter(variety: TeaVariety?) {
        selectedVarietyFilter.value = if (selectedVarietyFilter.value == variety) null else variety
    }

    fun toggleLowStockOnly(enabled: Boolean? = null) {
        showLowStockOnly.value = enabled ?: !showLowStockOnly.value
    }

    fun openAddEditor() {
        editingTea.value = null
        isEditorOpen.value = true
    }

    fun openEditEditor(item: TeaInventoryItem) {
        editingTea.value = item
        isEditorOpen.value = true
    }

    fun closeEditor() {
        isEditorOpen.value = false
        editingTea.value = null
    }

    fun saveTea(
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
    ) {
        viewModelScope.launch {
            val result = repository.saveTea(
                id = id,
                name = name,
                variety = variety,
                origin = origin,
                currentGrams = currentGrams,
                minThresholdGrams = minThresholdGrams,
                customTempC = customTempC,
                customSteepSeconds = customSteepSeconds,
                defaultServingGrams = defaultServingGrams,
                notes = notes
            )
            closeEditor()
            emitStockResultMessage(
                result = result,
                fallbackMessage = if (id == 0L) {
                    "Added ${result.item.name} to pantry"
                } else {
                    "Updated ${result.item.name}"
                }
            )
        }
    }

    fun adjustStock(item: TeaInventoryItem, deltaGrams: Int) {
        viewModelScope.launch {
            val result = repository.adjustStock(item.id, deltaGrams) ?: return@launch
            val actionVerb = if (deltaGrams < 0) "Used ${-deltaGrams}g" else "Added ${deltaGrams}g"
            emitStockResultMessage(
                result = result,
                fallbackMessage = "$actionVerb · ${result.item.name}: ${result.item.currentGrams}g left"
            )
        }
    }

    fun restockTea(item: TeaInventoryItem, addedGrams: Int) {
        viewModelScope.launch {
            val result = repository.restockTea(item.id, addedGrams) ?: return@launch
            _events.emit(
                UiEvent.ShowMessage("Restocked ${result.item.name} (+${addedGrams}g → ${result.item.currentGrams}g)")
            )
        }
    }

    fun deleteTea(item: TeaInventoryItem) {
        viewModelScope.launch {
            repository.deleteTea(item)
            if (_brewTimer.value.selectedTeaId == item.id) {
                resetTimer()
                _brewTimer.update { it.copy(selectedTeaId = null) }
            }
            _events.emit(UiEvent.ShowMessage("Removed ${item.name} from pantry"))
        }
    }

    fun loadStarterPantry() {
        viewModelScope.launch {
            repository.loadStarterPantry()
            _events.emit(UiEvent.ShowMessage("Loaded 5 starter teas into your caddy"))
        }
    }

    fun startBrewSetupForTea(item: TeaInventoryItem) {
        timerJob?.cancel()
        val steepSec = item.effectiveSteepSeconds
        _brewTimer.value = BrewTimerState(
            selectedTeaId = item.id,
            selectedVariety = item.variety,
            targetTempC = item.effectiveTempC,
            totalSeconds = steepSec,
            remainingSeconds = steepSec,
            servingGrams = item.defaultServingGrams,
            isRunning = false,
            isCompleted = false
        )
        currentDestination.value = AppDestination.BREW_GUIDE
    }

    fun selectGuideVariety(variety: TeaVariety) {
        timerJob?.cancel()
        _brewTimer.value = BrewTimerState(
            selectedTeaId = null,
            selectedVariety = variety,
            targetTempC = variety.recommendedTempC,
            totalSeconds = variety.recommendedSteepSeconds,
            remainingSeconds = variety.recommendedSteepSeconds,
            servingGrams = variety.leafGramsPer150ml.toInt().coerceAtLeast(2),
            isRunning = false,
            isCompleted = false
        )
    }

    fun adjustTimerDuration(deltaSeconds: Int) {
        _brewTimer.update { state ->
            if (state.isRunning) return@update state
            val updatedTotal = (state.totalSeconds + deltaSeconds).coerceIn(15, 600)
            state.copy(
                totalSeconds = updatedTotal,
                remainingSeconds = updatedTotal,
                isCompleted = false
            )
        }
    }

    fun toggleTimerRunning() {
        val current = _brewTimer.value
        if (current.isRunning) {
            timerJob?.cancel()
            _brewTimer.update { it.copy(isRunning = false) }
        } else {
            val startSeconds = if (current.remainingSeconds <= 0) current.totalSeconds else current.remainingSeconds
            _brewTimer.update {
                it.copy(remainingSeconds = startSeconds, isRunning = true, isCompleted = false)
            }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_brewTimer.value.remainingSeconds > 0) {
                    delay(1000L)
                    _brewTimer.update { state ->
                        val next = (state.remainingSeconds - 1).coerceAtLeast(0)
                        state.copy(
                            remainingSeconds = next,
                            isRunning = next > 0,
                            isCompleted = next == 0
                        )
                    }
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _brewTimer.update { state ->
            state.copy(
                remainingSeconds = state.totalSeconds,
                isRunning = false,
                isCompleted = false
            )
        }
    }

    fun completeBrewAndDeduct() {
        val timer = _brewTimer.value
        val teaId = timer.selectedTeaId ?: return
        viewModelScope.launch {
            val result = repository.brewCup(teaId, timer.servingGrams) ?: return@launch
            resetTimer()
            emitStockResultMessage(
                result = result,
                fallbackMessage = "Brewed ${result.item.name} (-${timer.servingGrams}g · ${result.item.currentGrams}g left)"
            )
        }
    }

    fun setUseFahrenheit(useFahrenheit: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setUseFahrenheit(useFahrenheit)
        }
    }

    fun setLowStockNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setLowStockNotificationsEnabled(enabled)
        }
    }

    fun sendTestNotification() {
        viewModelScope.launch {
            refreshNotificationPermission()
            val lowCount = uiState.value.lowStockTeas.size
            val sent = notifier.notifyTestAlert(lowCount)
            if (sent) {
                _events.emit(UiEvent.ShowMessage("Sent low-stock notification to your device"))
            } else {
                _events.emit(
                    UiEvent.ShowMessage(
                        "Notification permission is needed to post system alerts",
                        isAlert = true
                    )
                )
            }
        }
    }

    fun acknowledgeAlert(alertId: Long) {
        viewModelScope.launch {
            repository.acknowledgeAlert(alertId)
        }
    }

    fun acknowledgeAllAlerts() {
        viewModelScope.launch {
            repository.acknowledgeAllAlerts()
        }
    }

    fun clearAlertLogs() {
        viewModelScope.launch {
            repository.clearAlertLogs()
        }
    }

    private suspend fun emitStockResultMessage(result: StockUpdateResult, fallbackMessage: String) {
        if (result.droppedBelowThreshold) {
            val prefix = if (result.notificationSent) "Notification sent" else "Low stock alert"
            _events.emit(
                UiEvent.ShowMessage(
                    message = "$prefix: ${result.item.name} (${result.item.currentGrams}g < ${result.item.minThresholdGrams}g min)",
                    isAlert = true
                )
            )
        } else {
            _events.emit(UiEvent.ShowMessage(fallbackMessage))
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    class Factory(
        private val repository: TeaInventoryRepository,
        private val preferencesRepository: UserPreferencesRepository,
        private val notifier: LowStockNotifier
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeaCaddyViewModel(repository, preferencesRepository, notifier) as T
        }
    }
}
