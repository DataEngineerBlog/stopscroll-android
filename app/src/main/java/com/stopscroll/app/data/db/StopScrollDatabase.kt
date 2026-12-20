package com.stopscroll.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BlockEventEntity::class, FocusSessionEntity::class],
    version = 1,
    exportSchema = true
)
abstract class StopScrollDatabase : RoomDatabase() {
    abstract fun blockEventDao(): BlockEventDao
    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        @Volatile
        private var instance: StopScrollDatabase? = null

        fun getInstance(context: Context): StopScrollDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StopScrollDatabase::class.java,
                    "stopscroll.db"
                ).build().also { instance = it }
            }
        }
    }
}
