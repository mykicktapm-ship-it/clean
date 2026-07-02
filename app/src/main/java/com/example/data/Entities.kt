package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_trackers")
data class BlockedTracker(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val domain: String,
    val trackerType: String, // "Ad", "Analytics", "Social", "Tracker"
    val pageUrl: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "clean_logs")
data class CleanLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cleanType: String, // "Кэш", "Куки", "История", "Временные файлы"
    val amountCleared: Long, // in bytes
    val formattedAmount: String, // e.g. "45.2 MB" or "124 items"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "secure_bookmarks")
data class SecureBookmark(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)
