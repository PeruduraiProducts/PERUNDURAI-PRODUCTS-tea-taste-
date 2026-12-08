package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.TeaCaddyDatabase
import com.example.data.local.TeaInventoryRepository
import com.example.data.local.UserPreferencesRepository
import com.example.notifications.LowStockNotificationManager
import com.example.ui.AppDestination
import com.example.ui.TeaCaddyApp
import com.example.ui.TeaCaddyViewModel
import com.example.ui.theme.TeaCaddyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContext = applicationContext
        val database = TeaCaddyDatabase.getInstance(appContext)
        val preferencesRepository = UserPreferencesRepository(appContext)
        val notifier = LowStockNotificationManager(appContext)
        val repository = TeaInventoryRepository(
            dao = database.teaInventoryDao(),
            preferencesRepository = preferencesRepository,
            notifier = notifier
        )
        val openAlerts = intent?.getBooleanExtra(
            LowStockNotificationManager.EXTRA_OPEN_ALERTS,
            false
        ) == true

        setContent {
            TeaCaddyTheme {
                val vm: TeaCaddyViewModel = viewModel(
                    factory = TeaCaddyViewModel.Factory(
                        repository = repository,
                        preferencesRepository = preferencesRepository,
                        notifier = notifier
                    )
                )
                if (openAlerts) {
                    vm.navigateTo(AppDestination.ALERTS)
                }
                TeaCaddyApp(viewModel = vm)
            }
        }
    }
}
