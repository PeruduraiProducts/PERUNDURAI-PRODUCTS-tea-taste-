package com.example.data.local

import com.example.model.TeaVariety
import com.example.notifications.LowStockNotifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

data class StockUpdateResult(
    val item: TeaInventoryItem,
    val droppedBelowThreshold: Boolean,
    val notificationSent: Boolean
)

class TeaInventoryRepository(
    private val dao: TeaInventoryDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val notifier: LowStockNotifier
) {
    fun observeAllTeas(): Flow<List<TeaInventoryItem>> = dao.observeAllTeas()

    fun observeLowStockTeas(): Flow<List<TeaInventoryItem>> = dao.observeLowStockTeas()

    fun observeAlertLogs(): Flow<List<StockAlertLog>> = dao.observeAlertLogs()

    suspend fun saveTea(
        id: Long = 0L,
        name: String,
        variety: TeaVariety,
        origin: String,
        currentGrams: Int,
        minThresholdGrams: Int,
        customTempC: Int?,
        customSteepSeconds: Int?,
        defaultServingGrams: Int,
        notes: String
    ): StockUpdateResult {
        val now = System.currentTimeMillis()
        val sanitizedCurrent = currentGrams.coerceAtLeast(0)
        val sanitizedThreshold = minThresholdGrams.coerceAtLeast(0)
        val sanitizedServing = defaultServingGrams.coerceIn(1, 30)

        val previous = if (id > 0L) dao.getTeaById(id) else null
        val isNowLow = sanitizedCurrent < sanitizedThreshold
        val shouldTriggerAlert = when {
            !isNowLow -> false
            previous == null -> true
            !previous.lastAlertedBelowThreshold -> true
            previous.minThresholdGrams != sanitizedThreshold || previous.currentGrams != sanitizedCurrent -> true
            else -> false
        }

        val itemToSave = TeaInventoryItem(
            id = id,
            name = name.trim(),
            varietyName = variety.name,
            origin = origin.trim(),
            currentGrams = sanitizedCurrent,
            minThresholdGrams = sanitizedThreshold,
            customTempC = customTempC,
            customSteepSeconds = customSteepSeconds,
            defaultServingGrams = sanitizedServing,
            notes = notes.trim(),
            lastAlertedBelowThreshold = isNowLow,
            updatedAtMillis = now
        )

        val savedId = if (id > 0L) {
            dao.updateTea(itemToSave)
            id
        } else {
            dao.insertTea(itemToSave)
        }

        val savedItem = itemToSave.copy(id = savedId)
        val notificationSent = if (shouldTriggerAlert) {
            recordAndNotifyLowStock(savedItem)
        } else {
            false
        }

        return StockUpdateResult(
            item = savedItem,
            droppedBelowThreshold = shouldTriggerAlert,
            notificationSent = notificationSent
        )
    }

    suspend fun adjustStock(teaId: Long, deltaGrams: Int): StockUpdateResult? {
        val existing = dao.getTeaById(teaId) ?: return null
        val newGrams = (existing.currentGrams + deltaGrams).coerceAtLeast(0)
        val isNowLow = newGrams < existing.minThresholdGrams
        val crossedBelow = isNowLow && !existing.lastAlertedBelowThreshold
        val justHitZero = newGrams == 0 && existing.currentGrams > 0 && isNowLow

        val updated = existing.copy(
            currentGrams = newGrams,
            lastAlertedBelowThreshold = isNowLow,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.updateTea(updated)

        val shouldAlert = crossedBelow || justHitZero
        val notificationSent = if (shouldAlert) {
            recordAndNotifyLowStock(updated)
        } else {
            false
        }

        return StockUpdateResult(
            item = updated,
            droppedBelowThreshold = shouldAlert,
            notificationSent = notificationSent
        )
    }

    suspend fun brewCup(teaId: Long, gramsUsed: Int): StockUpdateResult? =
        adjustStock(teaId, -gramsUsed.coerceAtLeast(1))

    suspend fun restockTea(teaId: Long, addedGrams: Int): StockUpdateResult? =
        adjustStock(teaId, addedGrams.coerceAtLeast(1))

    suspend fun deleteTea(item: TeaInventoryItem) {
        dao.deleteTea(item)
    }

    suspend fun acknowledgeAlert(alertId: Long) {
        dao.acknowledgeAlert(alertId)
    }

    suspend fun acknowledgeAllAlerts() {
        dao.acknowledgeAllAlerts()
    }

    suspend fun clearAlertLogs() {
        dao.clearAlertLogs()
    }

    suspend fun loadStarterPantry() {
        val now = System.currentTimeMillis()
        val starterItems = listOf(
            TeaInventoryItem(
                name = "Uji First-Harvest Sencha",
                varietyName = TeaVariety.GREEN.name,
                origin = "Kyoto, Japan",
                currentGrams = 18,
                minThresholdGrams = 15,
                defaultServingGrams = 4,
                notes = "Sweet marine umami; steep 4g to test low-stock alert",
                lastAlertedBelowThreshold = false,
                updatedAtMillis = now
            ),
            TeaInventoryItem(
                name = "Alishan Jin Xuan Oolong",
                varietyName = TeaVariety.OOLONG_LIGHT.name,
                origin = "Chiayi, Taiwan",
                currentGrams = 75,
                minThresholdGrams = 25,
                defaultServingGrams = 4,
                notes = "Creamy milk oolong with gardenia aroma",
                lastAlertedBelowThreshold = false,
                updatedAtMillis = now - 1000
            ),
            TeaInventoryItem(
                name = "Silver Needle (Bai Hao)",
                varietyName = TeaVariety.WHITE.name,
                origin = "Fuding, China",
                currentGrams = 40,
                minThresholdGrams = 20,
                defaultServingGrams = 3,
                notes = "Delicate downy buds; honeyed melon finish",
                lastAlertedBelowThreshold = false,
                updatedAtMillis = now - 2000
            ),
            TeaInventoryItem(
                name = "Darjeeling First Flush",
                varietyName = TeaVariety.BLACK.name,
                origin = "West Bengal, India",
                currentGrams = 55,
                minThresholdGrams = 20,
                customTempC = 90,
                defaultServingGrams = 3,
                notes = "Floral muscatel notes; gentler 90°C brew",
                lastAlertedBelowThreshold = false,
                updatedAtMillis = now - 3000
            ),
            TeaInventoryItem(
                name = "Menghai Reserve Shou",
                varietyName = TeaVariety.PUERH.name,
                origin = "Yunnan, China",
                currentGrams = 120,
                minThresholdGrams = 30,
                defaultServingGrams = 5,
                notes = "Earthy, velvety dark liquor; great for gongfu",
                lastAlertedBelowThreshold = false,
                updatedAtMillis = now - 4000
            )
        )
        dao.insertTeas(starterItems)
    }

    private suspend fun recordAndNotifyLowStock(item: TeaInventoryItem): Boolean {
        dao.insertAlertLog(
            StockAlertLog(
                teaId = item.id,
                teaName = item.name,
                varietyName = item.varietyName,
                remainingGrams = item.currentGrams,
                thresholdGrams = item.minThresholdGrams
            )
        )
        val prefs = preferencesRepository.preferences.first()
        return if (prefs.lowStockNotificationsEnabled) {
            notifier.notifyLowStock(item)
        } else {
            false
        }
    }
}
