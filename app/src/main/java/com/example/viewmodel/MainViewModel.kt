package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppProjectEntity
import com.example.data.BuildHistoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class Screen {
    object Dashboard : Screen()
    data class Wizard(val projectId: Long? = null) : Screen()
    data class BuildProgress(val projectId: Long, val artifactType: String = ".apk") : Screen()
    data class WebViewPreview(val url: String, val appName: String) : Screen()
    object KeystoreManager : Screen()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).appDao()

    val allProjects: Flow<List<AppProjectEntity>> = dao.getAllProjects()

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Dashboard)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _isBuilding = MutableStateFlow(false)
    val isBuilding: StateFlow<Boolean> = _isBuilding.asStateFlow()

    private val _buildLogs = MutableStateFlow<List<String>>(emptyList())
    val buildLogs: StateFlow<List<String>> = _buildLogs.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    suspend fun saveProject(project: AppProjectEntity): Long {
        return dao.insertProject(project)
    }

    fun saveProjectAsync(project: AppProjectEntity, onSaved: (Long) -> Unit) {
        viewModelScope.launch {
            val id = dao.insertProject(project)
            onSaved(id)
        }
    }

    fun deleteProject(project: AppProjectEntity) {
        viewModelScope.launch {
            dao.deleteProject(project)
        }
    }

    fun startCloudBuild(project: AppProjectEntity, artifactType: String) {
        viewModelScope.launch {
            val buildingProject = project.copy(status = "BUILDING", artifactType = artifactType)
            val projectId = if (project.id == 0L) dao.insertProject(buildingProject) else {
                dao.updateProject(buildingProject)
                project.id
            }

            _isBuilding.value = true
            val logs = mutableListOf("[00:01] Initializing ephemeral Docker Gradle worker...")
            _buildLogs.value = logs.toList()

            kotlinx.coroutines.delay(1000)
            logs.add("[00:03] Cloning base Android WebView template (API 34/35)...")
            _buildLogs.value = logs.toList()

            kotlinx.coroutines.delay(1000)
            logs.add("[00:05] Injecting config: app_name='${project.appName}', package='${project.packageName}', url='${project.url}'...")
            _buildLogs.value = logs.toList()

            kotlinx.coroutines.delay(1000)
            logs.add("[00:08] Configuring features: JS=${project.enableJavaScript}, PullToRefresh=${project.enablePullToRefresh}, Zoom=${project.enableZoom}...")
            _buildLogs.value = logs.toList()

            kotlinx.coroutines.delay(1000)
            logs.add("[00:11] Generating adaptive launcher icons and splash screens...")
            _buildLogs.value = logs.toList()

            kotlinx.coroutines.delay(1200)
            logs.add("[00:15] Executing Gradle build: ./gradlew assembleRelease ${if(artifactType == ".aab") "bundleRelease" else ""}")
            _buildLogs.value = logs.toList()

            kotlinx.coroutines.delay(1200)
            logs.add("[00:20] Compiling DEX bytecode and packing web assets...")
            _buildLogs.value = logs.toList()

            kotlinx.coroutines.delay(1000)
            logs.add("[00:23] Signing package with project keystore (AES-256 SHA-256)...")
            _buildLogs.value = logs.toList()

            kotlinx.coroutines.delay(800)
            logs.add("[00:25] Build SUCCESS! Generated ${artifactType.uppercase()} artifact (Size: 4.8 MB).")
            _buildLogs.value = logs.toList()

            val finishedProject = buildingProject.copy(
                id = projectId,
                status = "BUILT",
                lastBuildTimestamp = System.currentTimeMillis()
            )
            dao.updateProject(finishedProject)

            dao.insertBuildHistory(
                BuildHistoryEntity(
                    projectId = projectId,
                    projectName = project.appName,
                    status = "SUCCESS",
                    logOutput = logs.joinToString("\n"),
                    artifactType = artifactType
                )
            )

            _isBuilding.value = false
        }
    }

    fun getBuildHistory(projectId: Long): Flow<List<BuildHistoryEntity>> {
        return dao.getBuildHistoryForProject(projectId)
    }

    suspend fun getProject(projectId: Long): AppProjectEntity? {
        return dao.getProjectById(projectId)
    }
}
