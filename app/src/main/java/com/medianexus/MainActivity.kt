package com.medianexus

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.io.File

class MainActivity : ComponentActivity() {

    private val viewModel: ScannerViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            viewModel.startScan()
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = { Text("Image Fixer") },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    ) { paddingValues ->
                        MainScreen(
                            modifier = Modifier.padding(paddingValues),
                            viewModel = viewModel,
                            onRequestPermission = { checkAndRequestPermissions() }
                        )
                    }
                }
            }
        }
    }

    private fun checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                    intent.addCategory("android.intent.category.DEFAULT")
                    intent.data = Uri.parse(String.format("package:%s", applicationContext.packageName))
                    startActivity(intent)
                } catch (e: Exception) {
                    val intent = Intent()
                    intent.action = Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION
                    startActivity(intent)
                }
            } else {
                viewModel.startScan()
            }
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier, viewModel: ScannerViewModel, onRequestPermission: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Button(
            onClick = onRequestPermission,
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Icon(Icons.Default.Build, contentDescription = "Scan")
            Spacer(Modifier.width(8.dp))
            Text("Scan DCIM Folder for Issues")
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (uiState) {
            is ScannerUiState.Idle -> {
                Text(
                    text = "Press the button above to begin scanning for dead folders and mismatched dates.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
            }
            is ScannerUiState.Scanning -> {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("Scanning folders recursively...")
            }
            is ScannerUiState.Success -> {
                val result = (uiState as ScannerUiState.Success).result
                ScanResultsView(result)
            }
            is ScannerUiState.Error -> {
                Text(
                    text = "Error: ${(uiState as ScannerUiState.Error).message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun ScanResultsView(result: com.medianexus.scanner.ScanResult) {
    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Scan Summary", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Media Files Found: ${result.mediaFiles.size}")
                Text("Dead (Empty) Folders: ${result.deadFolders.size}", color = if (result.deadFolders.isNotEmpty()) Color.Red else Color.Unspecified)
                Text("Mismatched Folders: ${result.mismatchedFolders.size}", color = if (result.mismatchedFolders.isNotEmpty()) Color.Red else Color.Unspecified)
            }
        }

        Text(text = "Mismatched Folders to Fix", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (result.mismatchedFolders.isEmpty() && result.deadFolders.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = "OK", tint = Color.Green)
                Spacer(modifier = Modifier.width(8.dp))
                Text("No issues found. Your gallery is perfectly organized!")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(result.mismatchedFolders) { folder ->
                    FolderItemView(folder, "Mismatched Folder (Dates don't align)")
                }
                items(result.deadFolders) { folder ->
                    FolderItemView(folder, "Dead Folder (Empty)")
                }
            }
        }
    }
}

@Composable
fun FolderItemView(folder: File, reason: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.errorContainer)
            .clickable { /* TBD: Interactive UI to fix/delete */ }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Warning, contentDescription = "Warning", tint = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = folder.name, style = MaterialTheme.typography.bodyLarge)
            Text(text = reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}
