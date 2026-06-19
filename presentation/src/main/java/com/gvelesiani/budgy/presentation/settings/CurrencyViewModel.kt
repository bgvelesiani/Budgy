package com.gvelesiani.budgy.presentation.settings

import androidx.lifecycle.ViewModel
import com.gvelesiani.budgy.domain.repository.CurrencyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CurrencyViewModel @Inject constructor(
    private val repository: CurrencyRepository
) : ViewModel() {
    val currencySymbol: StateFlow<String> = repository.currencySymbol
    val themeMode: StateFlow<String> = repository.themeMode

    fun setCurrency(symbol: String) = repository.setCurrency(symbol)
    fun setTheme(mode: String) = repository.setTheme(mode)
}
