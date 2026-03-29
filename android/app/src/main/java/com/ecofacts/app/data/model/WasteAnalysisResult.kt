package com.ecofacts.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data class representing the result of a waste item analysis.
 * Persistent in scan history.
 * @author Irtiza Aziz
 * @author Irtiza Aziz
 */
@Entity(tableName = "scan_history")
data class WasteAnalysisResult(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val itemName: String,
    val category: String, // Recyclable, Landfill, Compost, Hazardous
    val materialCode: String = "", // e.g., "PET-1", "HDPE-2"
    val description: String,
    val tips: List<String>,
    val ecoPoints: Int = 25,
    val scannedAt: Long = System.currentTimeMillis()
)

