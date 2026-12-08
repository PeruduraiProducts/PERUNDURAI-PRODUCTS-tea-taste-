package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TeaVariety

@Entity(tableName = "tea_inventory")
data class TeaInventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val varietyName: String,
    val origin: String = "",
    val currentGrams: Int,
    val minThresholdGrams: Int,
    val customTempC: Int? = null,
    val customSteepSeconds: Int? = null,
    val defaultServingGrams: Int = 3,
    val notes: String = "",
    val lastAlertedBelowThreshold: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val variety: TeaVariety
        get() = TeaVariety.fromName(varietyName)

    val effectiveTempC: Int
        get() = customTempC ?: variety.recommendedTempC

    val effectiveSteepSeconds: Int
        get() = customSteepSeconds ?: variety.recommendedSteepSeconds

    val isLowStock: Boolean
        get() = currentGrams < minThresholdGrams

    val isOutOfStock: Boolean
        get() = currentGrams <= 0
}
