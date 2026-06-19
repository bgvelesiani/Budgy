package com.gvelesiani.budgy.data.di

import com.gvelesiani.budgy.data.preferences.CurrencyPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {
    // CurrencyPreferences is @Singleton with @Inject constructor — Hilt resolves it automatically.
    // This module exists as an extension point for future preferences.
}
