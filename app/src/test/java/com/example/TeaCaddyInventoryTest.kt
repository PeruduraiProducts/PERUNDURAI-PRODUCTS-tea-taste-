package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.TeaCaddyDatabase
import com.example.data.local.TeaInventoryItem
import com.example.data.local.TeaInventoryRepository
import com.example.data.local.UserPreferencesRepository
import com.example.model.TeaVariety
import com.example.model.celsiusToFahrenheit
import com.example.model.formatTemperature
import com.example.notifications.LowStockNotifier
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TeaCaddyInventoryTest {

    private lateinit var database: TeaCaddyDatabase
    private lateinit var repository: TeaInventoryRepository
    private lateinit var fakeNotifier: FakeNotifier

    private class FakeNotifier : LowStockNotifier {
        val notifiedItems = mutableListOf<TeaInventoryItem>()
        override fun hasPermission(): Boolean = true
        override fun notifyLowStock(item: TeaInventoryItem): Boolean {
            notifiedItems.add(item)
            return true
        }
        override fun notifyTestAlert(lowStockCount: Int): Boolean = true
    }

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TeaCaddyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        fakeNotifier = FakeNotifier()
        val prefs = UserPreferencesRepository(context)
        repository = TeaInventoryRepository(
            dao = database.teaInventoryDao(),
            preferencesRepository = prefs,
            notifier = fakeNotifier
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun varietyTemperatures_areOrderedAndConvertedCorrectly() {
        assertTrue(TeaVariety.GREEN.recommendedTempC < TeaVariety.BLACK.recommendedTempC)
        assertTrue(TeaVariety.MATCHA.recommendedTempC < TeaVariety.OOLONG_ROASTED.recommendedTempC)
        assertEquals(172, celsiusToFahrenheit(78))
        assertEquals("78°C", formatTemperature(78, useFahrenheit = false))
        assertEquals("172°F", formatTemperature(78, useFahrenheit = true))
    }

    @Test
    fun thresholdNotification_triggersOnDropBelowMinimum_andResetsAfterRestock() = runBlocking {
        val initial = repository.saveTea(
            name = "Uji Sencha",
            variety = TeaVariety.GREEN,
            origin = "Kyoto",
            currentGrams = 22,
            minThresholdGrams = 15,
            customTempC = null,
            customSteepSeconds = null,
            defaultServingGrams = 4,
            notes = ""
        )
        assertFalse(initial.droppedBelowThreshold)
        assertEquals(0, fakeNotifier.notifiedItems.size)

        // Brew 4g -> 18g (still >= 15g)
        val firstBrew = repository.brewCup(initial.item.id, 4)!!
        assertFalse(firstBrew.droppedBelowThreshold)
        assertEquals(18, firstBrew.item.currentGrams)

        // Brew 4g -> 14g (< 15g threshold -> triggers notification + alert log)
        val secondBrew = repository.brewCup(initial.item.id, 4)!!
        assertTrue(secondBrew.droppedBelowThreshold)
        assertTrue(secondBrew.notificationSent)
        assertEquals(14, secondBrew.item.currentGrams)
        assertEquals(1, fakeNotifier.notifiedItems.size)

        val logs = repository.observeAlertLogs().first()
        assertEquals(1, logs.size)
        assertEquals(14, logs.first().remainingGrams)

        // Restock +20g -> 34g (>= 15g resets alert state)
        val restock = repository.restockTea(initial.item.id, 20)!!
        assertFalse(restock.item.isLowStock)
        assertFalse(restock.item.lastAlertedBelowThreshold)

        // Drop below threshold again -> triggers a fresh notification
        val dropAgain = repository.adjustStock(initial.item.id, -25)!!
        assertTrue(dropAgain.droppedBelowThreshold)
        assertEquals(2, fakeNotifier.notifiedItems.size)
    }
}
