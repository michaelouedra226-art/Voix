package com.example.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TtsHistoryDao {
    @Query("SELECT * FROM tts_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<TtsHistoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryItem(item: TtsHistoryItem): Long

    @Query("DELETE FROM tts_history WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Delete
    suspend fun delete(item: TtsHistoryItem)

    @Query("DELETE FROM tts_history")
    suspend fun clearAllHistory()
}
