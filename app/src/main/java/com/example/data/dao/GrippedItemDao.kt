package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.GrippedItem
import kotlinx.coroutines.flow.Flow

@Dao
interface GrippedItemDao {
    @Query("SELECT * FROM gripped_items ORDER BY dateScanned DESC")
    fun getAllItems(): Flow<List<GrippedItem>>

    @Query("SELECT * FROM gripped_items WHERE status = :status ORDER BY dateScanned DESC")
    fun getItemsByStatus(status: String): Flow<List<GrippedItem>>

    @Query("SELECT * FROM gripped_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Long): GrippedItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: GrippedItem): Long

    @Update
    suspend fun updateItem(item: GrippedItem)

    @Delete
    suspend fun deleteItem(item: GrippedItem)

    @Query("DELETE FROM gripped_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)
}
