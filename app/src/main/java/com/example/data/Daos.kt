package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedTrackerDao {
    @Query("SELECT * FROM blocked_trackers ORDER BY timestamp DESC LIMIT 100")
    fun getAllBlockedTrackers(): Flow<List<BlockedTracker>>

    @Query("SELECT COUNT(*) FROM blocked_trackers")
    fun getTrackerCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracker(tracker: BlockedTracker)

    @Query("DELETE FROM blocked_trackers")
    suspend fun clearAllTrackers()
}

@Dao
interface CleanLogDao {
    @Query("SELECT * FROM clean_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<CleanLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: CleanLog)

    @Query("DELETE FROM clean_logs")
    suspend fun clearAllLogs()
}

@Dao
interface SecureBookmarkDao {
    @Query("SELECT * FROM secure_bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<SecureBookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: SecureBookmark)

    @Query("DELETE FROM secure_bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Int)
}
