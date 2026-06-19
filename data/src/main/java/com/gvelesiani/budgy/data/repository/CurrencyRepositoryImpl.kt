package com.gvelesiani.budgy.data.repository

import com.gvelesiani.budgy.data.preferences.CurrencyPreferences
import com.gvelesiani.budgy.domain.repository.CurrencyRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class CurrencyRepositoryImpl @Inject constructor(
    private val prefs: CurrencyPreferences
) : CurrencyRepository {
    override val currencySymbol: StateFlow<String> get() = prefs.currencySymbol
    override fun setCurrency(symbol: String) = prefs.setCurrency(symbol)
    override val themeMode: StateFlow<String> get() = prefs.themeMode
    override fun setTheme(mode: String) = prefs.setTheme(mode)
}
