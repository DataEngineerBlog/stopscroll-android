package com.stopscroll.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class DayCountRow(
    val dayKey: String,
    val count: Int,
    val savedSeconds: Int
)

data class PlatformCountRow(
    val platformId: String,
    val count: Int,
    val savedSeconds: Int
)

data class HourCountRow(
    val hourOfDay: Int,
    val count: Int
)

@Dao
interface BlockEventDao {
    @Insert
    suspend fun insert(event: BlockEventEntity)

    @Query("SELECT * FROM block_events ORDER BY timestampMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int = 40): Flow<List<BlockEventEntity>>

    @Query("SELECT COUNT(*) FROM block_events WHERE dayKey = :dayKey AND actionTaken != 'ALLOWED_CONTINUE'")
    fun observeBlockedCountForDay(dayKey: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(savedSeconds), 0) FROM block_events WHERE dayKey = :dayKey AND actionTaken != 'ALLOWED_CONTINUE'")
    fun observeSavedSecondsForDay(dayKey: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM block_events WHERE dayKey = :dayKey AND platformId = :platformId AND actionTaken != 'ALLOWED_CONTINUE'")
    suspend fun getBlockedCountForPlatformDay(dayKey: String, platformId: String): Int

    @Query("SELECT COUNT(*) FROM block_events WHERE dayKey = :dayKey AND platformId = :platformId AND actionTaken = 'ALLOWED_CONTINUE'")
    suspend fun getAllowedCountForPlatformDay(dayKey: String, platformId: String): Int

    @Query(
        """
        SELECT dayKey, COUNT(*) AS count, COALESCE(SUM(savedSeconds), 0) AS savedSeconds
        FROM block_events
        WHERE dayKey >= :sinceDayKey AND actionTaken != 'ALLOWED_CONTINUE'
        GROUP BY dayKey
        ORDER BY dayKey ASC
        """
    )
    fun observeDailyStatsSince(sinceDayKey: String): Flow<List<DayCountRow>>

    @Query(
        """
        SELECT platformId, COUNT(*) AS count, COALESCE(SUM(savedSeconds), 0) AS savedSeconds
        FROM block_events
        WHERE dayKey >= :sinceDayKey AND actionTaken != 'ALLOWED_CONTINUE'
        GROUP BY platformId
        ORDER BY count DESC
        """
    )
    fun observePlatformBreakdownSince(sinceDayKey: String): Flow<List<PlatformCountRow>>

    @Query(
        """
        SELECT hourOfDay, COUNT(*) AS count
        FROM block_events
        WHERE dayKey >= :sinceDayKey AND actionTaken != 'ALLOWED_CONTINUE'
        GROUP BY hourOfDay
        ORDER BY hourOfDay ASC
        """
    )
    fun observeHourlyDistributionSince(sinceDayKey: String): Flow<List<HourCountRow>>

    @Query("SELECT COUNT(*) FROM block_events WHERE actionTaken != 'ALLOWED_CONTINUE'")
    fun observeTotalBlocked(): Flow<Int>

    @Query("SELECT COALESCE(SUM(savedSeconds), 0) FROM block_events WHERE actionTaken != 'ALLOWED_CONTINUE'")
    fun observeTotalSavedSeconds(): Flow<Int>

    @Query("SELECT DISTINCT dayKey FROM block_events WHERE actionTaken != 'ALLOWED_CONTINUE' ORDER BY dayKey DESC LIMIT 90")
    fun observeActiveDays(): Flow<List<String>>

    @Query("DELETE FROM block_events")
    suspend fun clearAll()
}

@Dao
interface FocusSessionDao {
    @Insert
    suspend fun insert(session: FocusSessionEntity)

    @Query("SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int = 20): Flow<List<FocusSessionEntity>>

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM focus_sessions WHERE dayKey = :dayKey AND completed = 1")
    fun observeFocusMinutesForDay(dayKey: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE completed = 1")
    fun observeTotalCompleted(): Flow<Int>

    @Query("DELETE FROM focus_sessions")
    suspend fun clearAll()
}
