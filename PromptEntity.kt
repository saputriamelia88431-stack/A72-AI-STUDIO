package com.a72.aistudio.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prompt_history")
data class PromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val promptType: String,
    val originalIdea: String,
    val generatedPrompt: String,
    val negativePrompt: String,
    val style: String,
    val language: String,
    val aspectRatio: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
