package com.a72.aistudio.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PromptDao {
    @Query("SELECT * FROM prompt_history ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PromptEntity>>

    @Query("SELECT * FROM prompt_history WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<PromptEntity>>

    @Insert
    suspend fun insert(item: PromptEntity): Long

    @Update
    suspend fun update(item: PromptEntity)

    @Delete
    suspend fun delete(item: PromptEntity)

    @Query("UPDATE prompt_history SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)
}
