package com.ecofacts.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ecofacts.app.data.model.RecyclingMistake
import kotlinx.coroutines.flow.Flow

/**
 * DAO for managing cached recycling mistakes.
 * @author Irtiza Aziz
 */
@Dao
interface RecyclingMistakeDao {
    
    @Query("SELECT * FROM recycling_mistakes ORDER BY id DESC")
    suspend fun getAllMistakes(): List<RecyclingMistake>
    
    @Query("SELECT * FROM recycling_mistakes WHERE fetchedDate = :date")
    suspend fun getMistakesByDate(date: String): List<RecyclingMistake>
    
    @Query("SELECT * FROM recycling_mistakes ORDER BY id DESC")
    fun getAllMistakesFlow(): Flow<List<RecyclingMistake>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistakes(mistakes: List<RecyclingMistake>)
    
    @Query("DELETE FROM recycling_mistakes")
    suspend fun deleteAll()
}
