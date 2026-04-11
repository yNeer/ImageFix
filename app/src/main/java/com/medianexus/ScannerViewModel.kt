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
                // In real app, you'd let user pick the directory, or scan the DCIM/Pictures folder
                val dcimDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM)
                val result = repository.scanDirectory(dcimDir)
                _uiState.value = ScannerUiState.Success(result)
            } catch (e: Exception) {
                _uiState.value = ScannerUiState.Error(e.message ?: "Unknown Error")
            }
        }
    }
}
