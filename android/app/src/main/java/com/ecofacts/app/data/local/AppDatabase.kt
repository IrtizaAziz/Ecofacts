package com.ecofacts.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ecofacts.app.data.model.EcoFact
import com.ecofacts.app.data.model.RecyclingMistake
import com.ecofacts.app.data.model.User
import com.ecofacts.app.data.model.WasteAnalysisResult

/**
 * Room Database for the Eco-Facts app.
 * Contains User, EcoFact, RecyclingMistake, and WasteAnalysisResult entities.
 * @author Irtiza Aziz
 */
@Database(
    entities = [
        User::class,
        EcoFact::class,
        RecyclingMistake::class,
        WasteAnalysisResult::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun ecoFactDao(): EcoFactDao
    abstract fun recyclingMistakeDao(): RecyclingMistakeDao
    abstract fun scanHistoryDao(): ScanHistoryDao

    companion object {
        const val DATABASE_NAME = "ecofacts_database"
    }
}
