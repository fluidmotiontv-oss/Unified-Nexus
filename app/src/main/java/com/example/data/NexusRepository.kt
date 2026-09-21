package com.example.data

import android.content.Context
import androidx.room.Room
import com.example.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class NexusRepository(context: Context) {
    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "nexus_database"
    ).build()

    private val dao = db.nexusDao()

    val projects: Flow<List<Project>> = dao.getAllProjects()
    val securityLogs: Flow<List<SecurityLog>> = dao.getRecentLogs()

    suspend fun createProject(name: String, description: String): Long {
        return dao.insertProject(Project(name = name, description = description))
    }

    fun getContentAssets(projectId: Long) = dao.getContentAssetsForProject(projectId)
    fun getMetrics(projectId: Long) = dao.getMetricsForProject(projectId)

    suspend fun saveContentAsset(asset: ContentAsset) = dao.insertContentAsset(asset)
    suspend fun saveMetrics(metrics: VentureMetrics) = dao.insertMetrics(metrics)
    suspend fun logSecurityEvent(type: String, details: String, severity: String) {
        dao.insertLog(SecurityLog(eventType = type, details = details, severity = severity))
    }

    suspend fun generateContent(prompt: String): String? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") return "API Key not configured in Secrets."
        
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(temperature = 0.7f)
        )
        
        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }
}
