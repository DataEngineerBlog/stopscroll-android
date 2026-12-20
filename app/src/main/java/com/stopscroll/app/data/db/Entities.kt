package com.stopscroll.app.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "block_events",
    indices = [Index(value = ["dayKey"]), Index(value = ["platformId"]), Index(value = ["timestampMillis"])]
)
data class BlockEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val dayKey: String,          // yyyy-MM-dd
    val hourOfDay: Int,          // 0..23
    val platformId: String,
    val packageName: String,
    val actionTaken: String,     // BACK_EXIT, MINDFUL_PAUSE, QUOTA_BLOCK, ONE_REEL_BLOCK, ALLOWED_CONTINUE
    val savedSeconds: Int
)

@Entity(
    tableName = "focus_sessions",
    indices = [Index(value = ["dayKey"])]
)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val dayKey: String,
    val durationMinutes: Int,
    val label: String,
    val completed: Boolean
)
