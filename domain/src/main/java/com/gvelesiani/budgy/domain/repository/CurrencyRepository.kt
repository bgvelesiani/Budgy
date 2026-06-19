package com.gvelesiani.budgy.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface CurrencyRepository {
    val currencySymbol: StateFlow<String>
    fun setCurrency(symbol: String)
    val themeMode: StateFlow<String>
    fun setTheme(mode: String)
}
