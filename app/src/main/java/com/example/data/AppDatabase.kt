package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BlockedTracker::class, CleanLog::class, SecureBookmark::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockedTrackerDao(): BlockedTrackerDao
    abstract fun cleanLogDao(): CleanLogDao
    abstract fun secureBookmarkDao(): SecureBookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cookie_cache_cleaner_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
