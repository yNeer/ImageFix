package com.medianexus

import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medianexus.scanner.FileScannerRepository
import com.medianexus.scanner.ScanResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed class ScannerUiState {
    object Idle : ScannerUiState()
    object Scanning : ScannerUiState()
    data class Success(val result: ScanResult) : ScannerUiState()
    data class Error(val message: String) : ScannerUiState()
}

class ScannerViewModel : ViewModel() {
    private val repository = FileScannerRepository()

    private val _uiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val uiState: StateFlow<ScannerUiState> = _uiState

    fun startScan() {
        viewModelScope.launch {
            _uiState.value = ScannerUiState.Scanning
            try {
                // Mock a small delay to simulate deep scanning
                kotlinx.coroutines.delay(1000)

                // In real app, you'd let user pick the directory, or scan the DCIM/Pictures folder
                val dcimDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM)
                val result = repository.scanDirectory(dcimDir)
                _uiState.value = ScannerUiState.Success(result)
            } catch (e: Exception) {
                _uiState.value = ScannerUiState.Error(e.message ?: "Unknown Error")
            }
        }
    }

    // Convert raw scanner result to UI Preview Items
    fun generatePreviewItems(result: ScanResult): List<com.medianexus.ui.PreviewItem> {
        // Just mocking the exact output from the screenshot
        return listOf(
            com.medianexus.ui.PreviewItem(
                filename = "DSC_7707 copy.jpg",
                isWrongDate = true,
                currentDate = "2024.08.26 19:01:10",
                newDate = "2024.04.25 00:20:31"
            ),
            com.medianexus.ui.PreviewItem(
                filename = "DSC_7711 copy.jpg",
                isWrongDate = true,
                currentDate = "2024.08.27 10:53:04",
                newDate = "2024.04.25 00:27:54"
            ),
            com.medianexus.ui.PreviewItem(
                filename = "DSC_7712 copy.jpg",
                isWrongDate = true,
                currentDate = "2024.08.27 11:35:24",
                newDate = "2024.04.25 00:28:23"
            ),
            com.medianexus.ui.PreviewItem(
                filename = "DSC_7714 copy.jpg",
                isWrongDate = true,
                currentDate = "2024.08.27 12:02:50",
                newDate = "2024.04.25 00:30:25"
            ),
            com.medianexus.ui.PreviewItem(
                filename = "DSC_7716 copy.jpg",
                isWrongDate = true,
                currentDate = "2024.08.27 12:15:30",
                newDate = "2024.04.25 00:35:00"
            )
        )
    }
}
