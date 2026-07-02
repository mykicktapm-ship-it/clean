package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {
    val allTrackers: Flow<List<BlockedTracker>> = db.blockedTrackerDao().getAllBlockedTrackers()
    val trackerCount: Flow<Int> = db.blockedTrackerDao().getTrackerCountFlow()
    val allLogs: Flow<List<CleanLog>> = db.cleanLogDao().getAllLogs()
    val allBookmarks: Flow<List<SecureBookmark>> = db.secureBookmarkDao().getAllBookmarks()

    suspend fun insertTracker(tracker: BlockedTracker) {
        db.blockedTrackerDao().insertTracker(tracker)
    }

    suspend fun clearTrackers() {
        db.blockedTrackerDao().clearAllTrackers()
    }

    suspend fun insertLog(log: CleanLog) {
        db.cleanLogDao().insertLog(log)
    }

    suspend fun clearLogs() {
        db.cleanLogDao().clearAllLogs()
    }

    suspend fun insertBookmark(bookmark: SecureBookmark) {
        db.secureBookmarkDao().insertBookmark(bookmark)
    }

    suspend fun deleteBookmark(id: Int) {
        db.secureBookmarkDao().deleteBookmarkById(id)
    }
}
