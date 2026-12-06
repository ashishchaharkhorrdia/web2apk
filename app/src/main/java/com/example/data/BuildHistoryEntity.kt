package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "build_history")
data class BuildHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val projectId: Long,
    val projectName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String, // SUCCESS, FAILED
    val logOutput: String,
    val artifactType: String
)
