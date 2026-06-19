package com.gvelesiani.budgy.presentation.theme

import androidx.compose.runtime.compositionLocalOf

val LocalCurrencySymbol = compositionLocalOf { "$" }

data class Currency(val symbol: String, val name: String)

val SupportedCurrencies = listOf(
    Currency("$", "US Dollar (USD)"),
    Currency("₾", "Georgian Lari (GEL)"),
    Currency("€", "Euro (EUR)"),
    Currency("£", "British Pound (GBP)"),
    Currency("¥", "Japanese Yen (JPY)"),
    Currency("₽", "Russian Ruble (RUB)"),
    Currency("₴", "Ukrainian Hryvnia (UAH)"),
    Currency("₺", "Turkish Lira (TRY)"),
)
