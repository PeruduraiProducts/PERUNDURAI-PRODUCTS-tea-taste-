package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.TeaInventoryItem

interface LowStockNotifier {
    fun hasPermission(): Boolean
    fun notifyLowStock(item: TeaInventoryItem): Boolean
    fun notifyTestAlert(lowStockCount: Int): Boolean
}

class LowStockNotificationManager(private val context: Context) : LowStockNotifier {

    init {
        createNotificationChannel()
    }

    override fun hasPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun notifyLowStock(item: TeaInventoryItem): Boolean {
        if (!hasPermission()) return false

        val title = if (item.currentGrams <= 0) {
            "Out of Tea: ${item.name}"
        } else {
            "Low Tea Stock: ${item.name}"
        }
        val body = if (item.currentGrams <= 0) {
            "0g remaining (${item.variety.displayName}). Below your ${item.minThresholdGrams}g minimum threshold."
        } else {
            "Only ${item.currentGrams}g left (${item.variety.displayName}) — below your ${item.minThresholdGrams}g minimum."
        }

        val notificationId = 2000 + (item.id.toInt() and 0x7FFF)
        return postNotification(notificationId, title, body)
    }

    override fun notifyTestAlert(lowStockCount: Int): Boolean {
        if (!hasPermission()) return false

        val title = if (lowStockCount > 0) {
            "TeaCaddy Low Stock Summary"
        } else {
            "TeaCaddy Alerts Active"
        }
        val body = if (lowStockCount > 0) {
            "$lowStockCount tea ${if (lowStockCount == 1) "variety is" else "varieties are"} currently below your minimum threshold."
        } else {
            "Low-stock alerts are ready. You'll be notified whenever a tea drops below its minimum grams."
        }

        return postNotification(TEST_NOTIFICATION_ID, title, body)
    }

    private fun postNotification(notificationId: Int, title: String, body: String): Boolean {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ALERTS, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_tea_leaf)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_description)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "tea_low_stock_alerts"
        const val EXTRA_OPEN_ALERTS = "extra_open_alerts"
        private const val TEST_NOTIFICATION_ID = 1099
    }
}
