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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.medianexus.ui.MainScreenUI
import com.medianexus.ui.PreviewScreenUI

class MainActivity : ComponentActivity() {

    private val viewModel: ScannerViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            viewModel.startScan()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = com.medianexus.ui.theme.DarkColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        viewModel = viewModel,
                        onRequestPermission = { checkAndRequestPermissions() }
                    )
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
fun AppNavigation(viewModel: ScannerViewModel, onRequestPermission: () -> Unit) {
    var currentScreen by remember { mutableStateOf("Main") }
    val uiState by viewModel.uiState.collectAsState()

    when (currentScreen) {
        "Main" -> {
            MainScreenUI(
                onScanRequested = onRequestPermission,
                onPreviewRequested = { currentScreen = "Preview" }
            )
        }
        "Preview" -> {
            when (uiState) {
                is ScannerUiState.Idle, is ScannerUiState.Scanning -> {
                    // Show a simple loading or wait for success
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is ScannerUiState.Success -> {
                    val result = (uiState as ScannerUiState.Success).result
                    val previewItems = viewModel.generatePreviewItems(result)

                    PreviewScreenUI(
                        items = previewItems,
                        onBack = { currentScreen = "Main" },
                        onCancel = { currentScreen = "Main" },
                        onStart = { /* Trigger fix logic here */ }
                    )
                }
                is ScannerUiState.Error -> {
                    // Handle error state
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("Error scanning files", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
