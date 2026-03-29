package com.ecofacts.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ecofacts.app.data.model.WasteAnalysisResult
import kotlinx.coroutines.flow.Flow

/**
 * DAO for managing locally saved scan history.
 * @author Irtiza Aziz
 */
@Dao
interface ScanHistoryDao {
    
    @Query("SELECT * FROM scan_history ORDER BY scannedAt DESC")
    suspend fun getAllScans(): List<WasteAnalysisResult>
    
    @Query("SELECT * FROM scan_history ORDER BY scannedAt DESC LIMIT 50")
    fun getRecentScansFlow(): Flow<List<WasteAnalysisResult>>
    
    @Query("SELECT * FROM scan_history WHERE id = :scanId")
    suspend fun getScanById(scanId: Int): WasteAnalysisResult?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: WasteAnalysisResult)
    
    @Query("DELETE FROM scan_history WHERE id NOT IN (SELECT id FROM scan_history ORDER BY scannedAt DESC LIMIT 100)")
    suspend fun deleteOldScans()
    
    @Query("DELETE FROM scan_history")
    suspend fun deleteAll()
}
