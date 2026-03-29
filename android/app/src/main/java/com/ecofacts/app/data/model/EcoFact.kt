package com.ecofacts.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data class representing an eco fact with environmental impact information.
 * Used in the daily facts feature and cached locally.
 * @author Irtiza Aziz
 * @author Irtiza Aziz
 */
@Entity(tableName = "eco_facts")
data class EcoFact(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fact: String,
    val impact: String,
    val fetchedDate: String = "" // Track when this was cached
)
