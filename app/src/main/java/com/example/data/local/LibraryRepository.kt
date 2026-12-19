package com.example.data.local

import kotlinx.coroutines.flow.Flow

class LibraryRepository(private val dao: LibraryDao) {
    val allItems: Flow<List<LibraryItemEntity>> = dao.observeAll()
    val recentItems: Flow<List<LibraryItemEntity>> = dao.observeRecent(limit = 6)
    val favorites: Flow<List<LibraryItemEntity>> = dao.observeFavorites()
    val totalCount: Flow<Int> = dao.observeTotalCount()

    fun observeById(id: Long): Flow<LibraryItemEntity?> = dao.observeById(id)
    fun observeCountByCategory(category: String): Flow<Int> = dao.observeCountByCategory(category)

    suspend fun saveItem(item: LibraryItemEntity): Long {
        val count = item.content.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        return dao.insert(item.copy(wordCount = count, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateItem(item: LibraryItemEntity) {
        val count = item.content.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        dao.update(item.copy(wordCount = count, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleFavorite(id: Long, current: Boolean) {
        dao.setFavorite(id, !current)
    }

    suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
