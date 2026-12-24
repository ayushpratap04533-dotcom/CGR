package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [OrderEntity::class], version = 1, exportSchema = false)
abstract class WholesaleDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: WholesaleDatabase? = null

        fun getInstance(context: Context): WholesaleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WholesaleDatabase::class.java,
                    "wholesaleflow_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
