package com.ecofacts.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data class representing a common recycling mistake.
 * @author Irtiza Aziz
 */
@Entity(tableName = "recycling_mistakes")
data class RecyclingMistake(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val icon: String, // Emoji or icon name
    val title: String,
    val description: String,
    val severity: String, // Low, Medium, High
    val level: Int = 1,
    val fetchedDate: String = ""
)
