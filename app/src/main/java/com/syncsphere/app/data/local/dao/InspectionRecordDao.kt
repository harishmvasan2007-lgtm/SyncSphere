package com.syncsphere.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.syncsphere.app.data.local.entity.InspectionRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InspectionRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: InspectionRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<InspectionRecordEntity>)

    @Query("SELECT * FROM inspection_records WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun getAllRecords(): Flow<List<InspectionRecordEntity>>

    @Query("SELECT * FROM inspection_records WHERE id = :id")
    suspend fun getRecordById(id: String): InspectionRecordEntity?

    @Query("SELECT * FROM inspection_records WHERE id = :id")
    fun getRecordByIdFlow(id: String): Flow<InspectionRecordEntity?>

    @Update
    suspend fun updateRecord(record: InspectionRecordEntity)

    @Delete
    suspend fun deleteRecord(record: InspectionRecordEntity)

    @Query("DELETE FROM inspection_records WHERE id = :id")
    suspend fun deleteRecordById(id: String)

    @Query("SELECT * FROM inspection_records WHERE isDeleted = 0 AND (syncStatus = 'PENDING_SYNC' OR syncStatus = 'FAILED')")
    fun getPendingRecords(): Flow<List<InspectionRecordEntity>>

    @Query("SELECT * FROM inspection_records WHERE syncStatus = 'PENDING_SYNC' OR syncStatus = 'FAILED' OR isDeleted = 1 OR syncStatus = 'PENDING_DELETE'")
    suspend fun getPendingRecordsList(): List<InspectionRecordEntity>

    @Query("SELECT COUNT(*) FROM inspection_records WHERE isDeleted = 0")
    suspend fun getRecordCount(): Int

    @Query("DELETE FROM inspection_records")
    suspend fun deleteAllRecords()
}
