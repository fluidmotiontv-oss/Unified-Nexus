package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "projects")
@Serializable
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "content_assets")
@Serializable
data class ContentAsset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val type: String, // "Storefront Copy", "Media Script", "E-Book Packaging"
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "venture_metrics")
@Serializable
data class VentureMetrics(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val arr: Double = 0.0,
    val ltv: Double = 0.0,
    val cac: Double = 0.0,
    val grossMargin: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_logs")
@Serializable
data class SecurityLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventType: String,
    val details: String,
    val severity: String, // "Low", "Medium", "High", "Critical"
    val timestamp: Long = System.currentTimeMillis()
)
