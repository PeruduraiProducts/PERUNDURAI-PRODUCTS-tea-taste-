package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TeaInventoryItem::class, StockAlertLog::class],
    version = 1,
    exportSchema = false
)
abstract class TeaCaddyDatabase : RoomDatabase() {
    abstract fun teaInventoryDao(): TeaInventoryDao

    companion object {
        @Volatile
        private var INSTANCE: TeaCaddyDatabase? = null

        fun getInstance(context: Context): TeaCaddyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TeaCaddyDatabase::class.java,
                    "tea_caddy_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
