package com.example.data.repository

import com.example.data.FoundItem
import com.example.data.dao.FoundItemDao
import kotlinx.coroutines.flow.Flow

class FoundItemRepository(private val dao: FoundItemDao) {
    val allFoundItems: Flow<List<FoundItem>> = dao.getAllFoundItems()

    val recentHistory: Flow<List<FoundItem>> = dao.getRecentHistory()

    fun getRecentHistory(limit: Int): Flow<List<FoundItem>> =
        dao.getRecentHistory(limit)

    fun getItemsByMinRarity(minScore: Double): Flow<List<FoundItem>> =
        dao.getItemsByMinRarity(minScore)

    fun searchFoundItems(query: String): Flow<List<FoundItem>> =
        dao.searchFoundItems(query)

    suspend fun insertItem(item: FoundItem): Long = dao.insertItem(item)

    suspend fun insertFoundItem(item: FoundItem): Long = dao.insertFoundItem(item)

    suspend fun insertAll(items: List<FoundItem>) = dao.insertAll(items)

    suspend fun updateItem(item: FoundItem) = dao.updateItem(item)

    suspend fun updateDamageNotes(id: Long, notes: String, timestamp: Long) =
        dao.updateDamageNotes(id, notes, timestamp)

    suspend fun updateStashedStatus(id: Long, isStashed: Boolean = true) =
        dao.updateStashedStatus(id, isStashed)

    suspend fun updateScanStickerPrice(id: Long, thriftPrice: Double, gripScore: Int, verdict: String) =
        dao.updateScanStickerPrice(id, thriftPrice, gripScore, verdict)

    suspend fun deleteItem(item: FoundItem) = dao.deleteItem(item)

    suspend fun deleteItemById(id: Long) = dao.deleteItemById(id)

    suspend fun getItemById(id: Long): FoundItem? = dao.getFoundItemById(id)

    suspend fun clearAll() = dao.clearAllFoundItems()
}
