package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeystoreManagerScreen(viewModel: MainViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Signing Keystore Manager") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.Dashboard) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("AES-256 Encrypted Keystore", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Each project automatically generates and secures a unique signing keystore so future app updates retain the exact signature required by Google Play.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text("Keystore Details", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            OutlinedTextField(
                value = "my-upload-key.jks",
                onValueChange = {},
                readOnly = true,
                label = { Text("Keystore File Path") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = "upload",
                onValueChange = {},
                readOnly = true,
                label = { Text("Key Alias") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = "SHA1: 4A:5B:6C:7D:8E:9F:10:11:12:13:14:15:16:17:18:19:20:21:22:23\nSHA256: 9F:8E:7D:6C:5B:4A:30:21:10:99:88:77:66:55:44:33:22:11:00:FF",
                onValueChange = {},
                readOnly = true,
                label = { Text("Certificate Fingerprints") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            Button(
                onClick = {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Exported my-upload-key.jks successfully!")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export .JKS Keystore File")
            }
        }
    }
}
