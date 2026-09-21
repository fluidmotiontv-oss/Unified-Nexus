package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NexusDao {
    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<Project>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project): Long

    @Query("SELECT * FROM content_assets WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getContentAssetsForProject(projectId: Long): Flow<List<ContentAsset>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContentAsset(asset: ContentAsset)

    @Query("SELECT * FROM venture_metrics WHERE projectId = :projectId LIMIT 1")
    fun getMetricsForProject(projectId: Long): Flow<VentureMetrics?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetrics(metrics: VentureMetrics)

    @Query("SELECT * FROM security_logs ORDER BY timestamp DESC LIMIT 50")
    fun getRecentLogs(): Flow<List<SecurityLog>>

    @Insert
    suspend fun insertLog(log: SecurityLog)
}
