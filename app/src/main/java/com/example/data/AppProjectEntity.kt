package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_projects")
data class AppProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val appName: String,
    val packageName: String,
    val url: String,
    val versionName: String = "1.0",
    val versionCode: Int = 1,
    val primaryColorHex: String = "#6200EE",
    val enableJavaScript: Boolean = true,
    val enablePullToRefresh: Boolean = true,
    val enableZoom: Boolean = true,
    val enableProgressBar: Boolean = true,
    val enableOfflineScreen: Boolean = true,
    val enableCamera: Boolean = false,
    val enableMic: Boolean = false,
    val enableLocation: Boolean = false,
    val enableFileUpload: Boolean = true,
    val admobBannerId: String = "",
    val status: String = "DRAFT", // DRAFT, BUILDING, BUILT, FAILED
    val lastBuildTimestamp: Long = System.currentTimeMillis(),
    val artifactType: String = ".apk" // .apk or .aab
)
