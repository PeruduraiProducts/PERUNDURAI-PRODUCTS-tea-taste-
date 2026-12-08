package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TeaVariety

@Entity(tableName = "stock_alert_logs")
data class StockAlertLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val teaId: Long,
    val teaName: String,
    val varietyName: String,
    val remainingGrams: Int,
    val thresholdGrams: Int,
    val triggeredAtMillis: Long = System.currentTimeMillis(),
    val acknowledged: Boolean = false
) {
    val variety: TeaVariety
        get() = TeaVariety.fromName(varietyName)
}
