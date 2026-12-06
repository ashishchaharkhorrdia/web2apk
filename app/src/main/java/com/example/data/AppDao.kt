package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM app_projects ORDER BY lastBuildTimestamp DESC")
    fun getAllProjects(): Flow<List<AppProjectEntity>>

    @Query("SELECT * FROM app_projects WHERE id = :projectId")
    suspend fun getProjectById(projectId: Long): AppProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: AppProjectEntity): Long

    @Update
    suspend fun updateProject(project: AppProjectEntity)

    @Delete
    suspend fun deleteProject(project: AppProjectEntity)

    @Query("SELECT * FROM build_history WHERE projectId = :projectId ORDER BY timestamp DESC")
    fun getBuildHistoryForProject(projectId: Long): Flow<List<BuildHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuildHistory(history: BuildHistoryEntity): Long
}
