package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val room: String,
    val winPercentage: Float,
    val timestamp: String,
    val rawConfigSignature: String = ""
)
