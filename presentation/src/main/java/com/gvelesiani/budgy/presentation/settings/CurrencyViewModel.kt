package com.gvelesiani.budgy.presentation.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gvelesiani.budgy.domain.repository.CurrencyRepository
import com.gvelesiani.budgy.domain.usecase.export.ExportDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CurrencyViewModel @Inject constructor(
    private val repository: CurrencyRepository,
    private val exportDataUseCase: ExportDataUseCase
) : ViewModel() {

    val currencySymbol: StateFlow<String> = repository.currencySymbol
    val themeMode: StateFlow<String> = repository.themeMode

    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    private val _shareUri = MutableSharedFlow<Uri>()
    val shareUri: SharedFlow<Uri> = _shareUri.asSharedFlow()

    fun setCurrency(symbol: String) = repository.setCurrency(symbol)
    fun setTheme(mode: String) = repository.setTheme(mode)

    fun exportData() {
        if (_exportState.value == ExportState.Loading) return
        viewModelScope.launch {
            _exportState.value = ExportState.Loading
            runCatching { exportDataUseCase() }
                .onSuccess { uriString ->
                    _exportState.value = ExportState.Idle
                    _shareUri.emit(Uri.parse(uriString))
                }
                .onFailure { e ->
                    _exportState.value = ExportState.Error(e.message ?: "Export failed")
                }
        }
    }

    fun clearExportError() { _exportState.value = ExportState.Idle }
}

sealed interface ExportState {
    data object Idle : ExportState
    data object Loading : ExportState
    data class Error(val message: String) : ExportState
}
