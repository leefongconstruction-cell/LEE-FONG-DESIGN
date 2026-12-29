package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RoomProjectEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HuanShiDatabase : RoomDatabase() {
    abstract fun roomProjectDao(): RoomProjectDao

    companion object {
        @Volatile
        private var INSTANCE: HuanShiDatabase? = null

        fun getInstance(context: Context): HuanShiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HuanShiDatabase::class.java,
                    "huanshi_rooms.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
