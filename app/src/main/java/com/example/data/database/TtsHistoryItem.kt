package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tts_history")
data class TtsHistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val voiceName: String,
    val voiceGender: String,
    val pitch: Float,
    val speed: Float,
    val filePath: String, // Local path in app private files dir
    val timestamp: Long = System.currentTimeMillis(),
    val durationMs: Long = 0L // To show audio playing length
)
