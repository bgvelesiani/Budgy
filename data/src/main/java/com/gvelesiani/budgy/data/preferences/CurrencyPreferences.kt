package com.gvelesiani.budgy.data.preferences

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CurrencyPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("budgy_prefs", Context.MODE_PRIVATE)

    private val _currencySymbol = MutableStateFlow(
        prefs.getString(KEY_CURRENCY, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY
    )
    val currencySymbol: StateFlow<String> = _currencySymbol.asStateFlow()

    fun setCurrency(symbol: String) {
        prefs.edit().putString(KEY_CURRENCY, symbol).apply()
        _currencySymbol.value = symbol
    }

    private val _themeMode = MutableStateFlow(
        prefs.getString(KEY_THEME, DEFAULT_THEME) ?: DEFAULT_THEME
    )
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    fun setTheme(mode: String) {
        prefs.edit().putString(KEY_THEME, mode).apply()
        _themeMode.value = mode
    }

    companion object {
        private const val KEY_CURRENCY = "currency_symbol"
        const val DEFAULT_CURRENCY = "$"
        private const val KEY_THEME = "theme_mode"
        const val DEFAULT_THEME = "SYSTEM"
    }
}
