package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.FoundItem
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for the [FoundItem] entity.
 * Provides comprehensive CRUD operations and queries to insert scanned/captured items
 * and fetch the recent treasure discovery history list.
 */
@Dao
interface FoundItemDao {

    // --- CREATE (Insert) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: FoundItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoundItem(item: FoundItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FoundItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFoundItems(items: List<FoundItem>)

    // --- READ (Query / History) ---

    @Query("SELECT * FROM found_items ORDER BY timestamp DESC")
    fun getAllFoundItems(): Flow<List<FoundItem>>

    @Query("SELECT * FROM found_items ORDER BY timestamp DESC")
    fun getRecentHistory(): Flow<List<FoundItem>>

    @Query("SELECT * FROM found_items ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentHistory(limit: Int): Flow<List<FoundItem>>

    @Query("SELECT * FROM found_items WHERE id = :id LIMIT 1")
    suspend fun getFoundItemById(id: Long): FoundItem?

    @Query("SELECT * FROM found_items WHERE rarityScore >= :minScore ORDER BY rarityScore DESC, timestamp DESC")
    fun getItemsByMinRarity(minScore: Double): Flow<List<FoundItem>>

    @Query(
        "SELECT * FROM found_items WHERE name LIKE '%' || :query || '%' " +
            "OR brand LIKE '%' || :query || '%' " +
            "OR category LIKE '%' || :query || '%' " +
            "OR aiDescription LIKE '%' || :query || '%' " +
            "OR preExistingDamageNotes LIKE '%' || :query || '%' " +
            "ORDER BY timestamp DESC"
    )
    fun searchFoundItems(query: String): Flow<List<FoundItem>>

    // --- UPDATE ---

    @Update
    suspend fun updateItem(item: FoundItem)

    @Update
    suspend fun updateFoundItem(item: FoundItem)

    @Query("UPDATE found_items SET preExistingDamageNotes = :notes, damageLoggedTimestamp = :timestamp WHERE id = :id")
    suspend fun updateDamageNotes(id: Long, notes: String, timestamp: Long)

    @Query("UPDATE found_items SET isStashed = :isStashed WHERE id = :id")
    suspend fun updateStashedStatus(id: Long, isStashed: Boolean)

    @Query("UPDATE found_items SET thriftPrice = :thriftPrice, gripScore = :gripScore, verdict = :verdict WHERE id = :id")
    suspend fun updateScanStickerPrice(id: Long, thriftPrice: Double, gripScore: Int, verdict: String)

    // --- DELETE ---

    @Delete
    suspend fun deleteItem(item: FoundItem)

    @Delete
    suspend fun deleteFoundItem(item: FoundItem)

    @Query("DELETE FROM found_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    @Query("DELETE FROM found_items WHERE id = :id")
    suspend fun deleteFoundItemById(id: Long)

    @Query("DELETE FROM found_items")
    suspend fun clearAllFoundItems()
}
