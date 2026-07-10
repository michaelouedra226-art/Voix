package com.example.data.repository

import com.example.data.VoxPrefs
import com.example.data.database.TtsHistoryDao
import com.example.data.database.TtsHistoryItem
import kotlinx.coroutines.flow.Flow

class TtsRepository(
    private val dao: TtsHistoryDao,
    val prefs: VoxPrefs
) {
    val allHistory: Flow<List<TtsHistoryItem>> = dao.getAllHistory()

    suspend fun insertHistoryItem(item: TtsHistoryItem): Long {
        return dao.insertHistoryItem(item)
    }

    suspend fun deleteById(id: Int) {
        dao.deleteById(id)
    }

    suspend fun delete(item: TtsHistoryItem) {
        dao.delete(item)
    }

    suspend fun clearHistory() {
        dao.clearAllHistory()
    }
}
