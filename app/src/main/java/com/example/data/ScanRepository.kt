package com.example.data

import kotlinx.coroutines.flow.Flow

class ScanRepository(private val dao: ScanRecordDao) {
    val allRecordsFlow: Flow<List<ScanRecord>> = dao.getAllRecordsFlow()

    fun getRecordsForUserFlow(userId: String): Flow<List<ScanRecord>> {
        return dao.getRecordsForUserFlow(userId)
    }

    suspend fun saveScanRecord(record: ScanRecord) {
        dao.insertRecord(record)
    }

    suspend fun deleteRecord(id: Long) {
        dao.deleteRecordById(id)
    }

    suspend fun clearUserRecords(userId: String) {
        dao.clearRecordsForUser(userId)
    }

    suspend fun clearAll() {
        dao.clearAllRecords()
    }
}
