package com.example.data.repository

import com.example.data.dao.GrippedItemDao
import com.example.data.model.GrippedItem
import kotlinx.coroutines.flow.Flow

class GrippedItemRepository(private val dao: GrippedItemDao) {
    val allItems: Flow<List<GrippedItem>> = dao.getAllItems()

    suspend fun insertItem(item: GrippedItem): Long = dao.insertItem(item)

    suspend fun updateItem(item: GrippedItem) = dao.updateItem(item)

    suspend fun deleteItem(item: GrippedItem) = dao.deleteItem(item)

    suspend fun deleteItemById(id: Long) = dao.deleteItemById(id)

    suspend fun getItemById(id: Long): GrippedItem? = dao.getItemById(id)
}
