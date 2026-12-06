package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppProjectEntity
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizardScreen(
    viewModel: MainViewModel,
    projectId: Long?
) {
    val coroutineScope = rememberCoroutineScope()
    var currentStep by remember { mutableStateOf(1) }

    var appName by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("com.brand.myapp") }
    var url by remember { mutableStateOf("https://") }
    var versionName by remember { mutableStateOf("1.0") }
    var versionCode by remember { mutableStateOf("1") }
    var primaryColorHex by remember { mutableStateOf("#6200EE") }
    var enableJavaScript by remember { mutableStateOf(true) }
    var enablePullToRefresh by remember { mutableStateOf(true) }
    var enableZoom by remember { mutableStateOf(true) }
    var enableProgressBar by remember { mutableStateOf(true) }
    var enableOfflineScreen by remember { mutableStateOf(true) }
    var enableCamera by remember { mutableStateOf(false) }
    var enableMic by remember { mutableStateOf(false) }
    var enableLocation by remember { mutableStateOf(false) }
    var enableFileUpload by remember { mutableStateOf(true) }
    var admobBannerId by remember { mutableStateOf("") }
    var artifactType by remember { mutableStateOf(".apk") }

    var isLoaded by remember { mutableStateOf(projectId == null) }

    LaunchedEffect(projectId) {
        if (projectId != null) {
            val proj = viewModel.getProject(projectId)
            if (proj != null) {
                appName = proj.appName
                packageName = proj.packageName
                url = proj.url
                versionName = proj.versionName
                versionCode = proj.versionCode.toString()
                primaryColorHex = proj.primaryColorHex
                enableJavaScript = proj.enableJavaScript
                enablePullToRefresh = proj.enablePullToRefresh
                enableZoom = proj.enableZoom
                enableProgressBar = proj.enableProgressBar
                enableOfflineScreen = proj.enableOfflineScreen
                enableCamera = proj.enableCamera
                enableMic = proj.enableMic
                enableLocation = proj.enableLocation
                enableFileUpload = proj.enableFileUpload
                admobBannerId = proj.admobBannerId
                artifactType = proj.artifactType
            }
            isLoaded = true
        }
    }

    if (!isLoaded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (projectId == null) "Create New App Project" else "Edit App Configuration") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.Dashboard) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StepIndicator(1, "URL", currentStep >= 1, Modifier.weight(1f))
                StepIndicator(2, "Branding", currentStep >= 2, Modifier.weight(1f))
                StepIndicator(3, "WebView", currentStep >= 3, Modifier.weight(1f))
                StepIndicator(4, "Build", currentStep >= 4, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentStep) {
                    1 -> Step1Url(url = url, onUrlChanged = { url = it })
                    2 -> Step2Branding(
                        appName = appName,
                        onAppNameChanged = {
                            appName = it
                            if (packageName == "com.brand.myapp" || packageName.isEmpty()) {
                                val sanitized = it.lowercase().replace(Regex("[^a-z0-9]"), "")
                                if (sanitized.isNotEmpty()) {
                                    packageName = "com.brand.$sanitized"
                                }
                            }
                        },
                        packageName = packageName,
                        onPackageNameChanged = { packageName = it },
                        versionName = versionName,
                        onVersionNameChanged = { versionName = it },
                        versionCode = versionCode,
                        onVersionCodeChanged = { versionCode = it },
                        primaryColorHex = primaryColorHex,
                        onColorChanged = { primaryColorHex = it }
                    )
                    3 -> Step3WebView(
                        enableJavaScript = enableJavaScript,
                        onJsChanged = { enableJavaScript = it },
                        enablePullToRefresh = enablePullToRefresh,
                        onPtrChanged = { enablePullToRefresh = it },
                        enableZoom = enableZoom,
                        onZoomChanged = { enableZoom = it },
                        enableProgressBar = enableProgressBar,
                        onProgressChanged = { enableProgressBar = it },
                        enableOfflineScreen = enableOfflineScreen,
                        onOfflineChanged = { enableOfflineScreen = it },
                        enableFileUpload = enableFileUpload,
                        onFileUploadChanged = { enableFileUpload = it }
                    )
                    4 -> Step4Build(
                        enableCamera = enableCamera,
                        onCameraChanged = { enableCamera = it },
                        enableMic = enableMic,
                        onMicChanged = { enableMic = it },
                        enableLocation = enableLocation,
                        onLocationChanged = { enableLocation = it },
                        admobBannerId = admobBannerId,
                        onAdmobChanged = { admobBannerId = it },
                        artifactType = artifactType,
                        onArtifactChanged = { artifactType = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (currentStep > 1) {
                    OutlinedButton(onClick = { currentStep-- }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Previous")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (currentStep < 4) {
                    Button(onClick = { currentStep++ }) {
                        Text("Next Step")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                } else {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                val project = AppProjectEntity(
                                    id = projectId ?: 0L,
                                    appName = if (appName.isBlank()) "My Web App" else appName,
                                    packageName = if (packageName.isBlank()) "com.brand.webapp" else packageName,
                                    url = if (url.isBlank()) "https://google.com" else url,
                                    versionName = if (versionName.isBlank()) "1.0" else versionName,
                                    versionCode = versionCode.toIntOrNull() ?: 1,
                                    primaryColorHex = primaryColorHex,
                                    enableJavaScript = enableJavaScript,
                                    enablePullToRefresh = enablePullToRefresh,
                                    enableZoom = enableZoom,
                                    enableProgressBar = enableProgressBar,
                                    enableOfflineScreen = enableOfflineScreen,
                                    enableCamera = enableCamera,
                                    enableMic = enableMic,
                                    enableLocation = enableLocation,
                                    enableFileUpload = enableFileUpload,
                                    admobBannerId = admobBannerId,
                                    status = "DRAFT",
                                    artifactType = artifactType
                                )
                                val savedId = viewModel.saveProject(project)
                                viewModel.navigateTo(Screen.BuildProgress(savedId, artifactType))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save & Build APK")
                    }
                }
            }
        }
    }
}

@Composable
fun StepIndicator(stepNum: Int, title: String, isActive: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(
                    if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(2.dp)
                )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$stepNum. $title",
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    }
}

@Composable
fun Step1Url(url: String, onUrlChanged: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Enter Website URL", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Provide any https:// website URL you want to convert into a native Android app.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        OutlinedTextField(
            value = url,
            onValueChange = onUrlChanged,
            label = { Text("Website URL (https://...)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Language, contentDescription = null) }
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Auto-Validation Ready", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("URL syntax is validated and redirects are resolved automatically during build preparation.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun Step2Branding(
    appName: String,
    onAppNameChanged: (String) -> Unit,
    packageName: String,
    onPackageNameChanged: (String) -> Unit,
    versionName: String,
    onVersionNameChanged: (String) -> Unit,
    versionCode: String,
    onVersionCodeChanged: (String) -> Unit,
    primaryColorHex: String,
    onColorChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("App Branding & Identity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Configure your app name, package ID, and primary color theme.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        OutlinedTextField(
            value = appName,
            onValueChange = onAppNameChanged,
            label = { Text("App Name (e.g. My Shop)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = packageName,
            onValueChange = onPackageNameChanged,
            label = { Text("Package Name (e.g. com.brand.app)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = versionName,
                onValueChange = onVersionNameChanged,
                label = { Text("Version Name") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = versionCode,
                onValueChange = onVersionCodeChanged,
                label = { Text("Version Code") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Text("Theme Primary Color", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        val colors = listOf("#6200EE", "#14A800", "#FF5722", "#00BCD4", "#E91E63", "#3F51B5")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            colors.forEach { hex ->
                val isSelected = primaryColorHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            color = android.graphics.Color.parseColor(hex).let { Color(it) },
                            shape = RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun Step3WebView(
    enableJavaScript: Boolean,
    onJsChanged: (Boolean) -> Unit,
    enablePullToRefresh: Boolean,
    onPtrChanged: (Boolean) -> Unit,
    enableZoom: Boolean,
    onZoomChanged: (Boolean) -> Unit,
    enableProgressBar: Boolean,
    onProgressChanged: (Boolean) -> Unit,
    enableOfflineScreen: Boolean,
    onOfflineChanged: (Boolean) -> Unit,
    enableFileUpload: Boolean,
    onFileUploadChanged: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("WebView Capabilities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Fine-tune how your website behaves inside the native Android container.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        SettingToggleItem("JavaScript Execution", "Enable full JS support for modern web apps", enableJavaScript, onJsChanged)
        SettingToggleItem("Pull-to-Refresh", "Swipe down to reload the current webpage", enablePullToRefresh, onPtrChanged)
        SettingToggleItem("Pinch & Spread Zoom", "Allow users to zoom in and out of pages", enableZoom, onZoomChanged)
        SettingToggleItem("Loading Progress Bar", "Show top indicator bar while pages load", enableProgressBar, onProgressChanged)
        SettingToggleItem("Custom Offline Screen", "Display friendly retry UI when internet drops", enableOfflineScreen, onOfflineChanged)
        SettingToggleItem("File Upload / Downloads", "Support file pickers and download manager", enableFileUpload, onFileUploadChanged)
    }
}

@Composable
fun Step4Build(
    enableCamera: Boolean,
    onCameraChanged: (Boolean) -> Unit,
    enableMic: Boolean,
    onMicChanged: (Boolean) -> Unit,
    enableLocation: Boolean,
    onLocationChanged: (Boolean) -> Unit,
    admobBannerId: String,
    onAdmobChanged: (String) -> Unit,
    artifactType: String,
    onArtifactChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Permissions & Build Output", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Configure optional device permissions and build artifact format.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        SettingToggleItem("Camera Permission", "Allow website access to device camera", enableCamera, onCameraChanged)
        SettingToggleItem("Microphone Permission", "Allow website access to microphone", enableMic, onMicChanged)
        SettingToggleItem("Location GPS Permission", "Allow website access to device GPS location", enableLocation, onLocationChanged)

        OutlinedTextField(
            value = admobBannerId,
            onValueChange = onAdmobChanged,
            label = { Text("Google AdMob Banner ID (Optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text("Build Artifact Format", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FilterChip(
                selected = artifactType == ".apk",
                onClick = { onArtifactChanged(".apk") },
                label = { Text(".APK (Direct Install)") },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = artifactType == ".aab",
                onClick = { onArtifactChanged(".aab") },
                label = { Text(".AAB (Google Play)") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SettingToggleItem(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
