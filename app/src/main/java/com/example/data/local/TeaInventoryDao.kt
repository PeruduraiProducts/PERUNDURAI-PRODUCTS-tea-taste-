package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TeaInventoryDao {
    @Query("SELECT * FROM tea_inventory ORDER BY (currentGrams < minThresholdGrams) DESC, updatedAtMillis DESC")
    fun observeAllTeas(): Flow<List<TeaInventoryItem>>

    @Query("SELECT * FROM tea_inventory WHERE currentGrams < minThresholdGrams ORDER BY currentGrams ASC")
    fun observeLowStockTeas(): Flow<List<TeaInventoryItem>>

    @Query("SELECT * FROM tea_inventory WHERE id = :id LIMIT 1")
    suspend fun getTeaById(id: Long): TeaInventoryItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTea(item: TeaInventoryItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeas(items: List<TeaInventoryItem>): List<Long>

    @Update
    suspend fun updateTea(item: TeaInventoryItem)

    @Delete
    suspend fun deleteTea(item: TeaInventoryItem)

    @Query("SELECT * FROM stock_alert_logs ORDER BY triggeredAtMillis DESC LIMIT 50")
    fun observeAlertLogs(): Flow<List<StockAlertLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlertLog(log: StockAlertLog): Long

    @Query("UPDATE stock_alert_logs SET acknowledged = 1 WHERE id = :alertId")
    suspend fun acknowledgeAlert(alertId: Long)

    @Query("UPDATE stock_alert_logs SET acknowledged = 1")
    suspend fun acknowledgeAllAlerts()

    @Query("DELETE FROM stock_alert_logs")
    suspend fun clearAlertLogs()
}
