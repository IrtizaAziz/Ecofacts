package com.ecofacts.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ecofacts.app.data.model.EcoFact
import kotlinx.coroutines.flow.Flow

/**
 * DAO for managing cached eco facts.
 * @author Irtiza Aziz
 */
@Dao
interface EcoFactDao {
    
    @Query("SELECT * FROM eco_facts ORDER BY id DESC LIMIT 1")
    suspend fun getLatestFact(): EcoFact?
    
    @Query("SELECT * FROM eco_facts WHERE fetchedDate = :date LIMIT 1")
    suspend fun getFactByDate(date: String): EcoFact?
    
    @Query("SELECT * FROM eco_facts ORDER BY id DESC")
    fun getAllFactsFlow(): Flow<List<EcoFact>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFact(fact: EcoFact)
    
    @Query("DELETE FROM eco_facts WHERE id NOT IN (SELECT id FROM eco_facts ORDER BY id DESC LIMIT 30)")
    suspend fun deleteOldFacts()
}
