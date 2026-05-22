package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanRecordDao {
    @Query("SELECT * FROM scan_records ORDER BY id DESC")
    fun getAllRecordsFlow(): Flow<List<ScanRecord>>

    @Query("SELECT * FROM scan_records WHERE userId = :userId ORDER BY id DESC")
    fun getRecordsForUserFlow(userId: String): Flow<List<ScanRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ScanRecord)

    @Query("DELETE FROM scan_records WHERE id = :id")
    suspend fun deleteRecordById(id: Long)

    @Query("DELETE FROM scan_records WHERE userId = :userId")
    suspend fun clearRecordsForUser(userId: String)

    @Query("DELETE FROM scan_records")
    suspend fun clearAllRecords()
}
