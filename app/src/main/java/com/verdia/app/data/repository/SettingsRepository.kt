package com.verdia.app.data.repository

import com.verdia.app.data.preferences.ThemeMode
import com.verdia.app.data.preferences.UserPreferencesDataSource
import com.verdia.app.data.preferences.UserSettings
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface SettingsRepository {
    val settings: Flow<UserSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDynamicColor(enabled: Boolean)
    suspend fun setRemindersEnabled(enabled: Boolean)
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val prefs: UserPreferencesDataSource
) : SettingsRepository {
    override val settings: Flow<UserSettings> = prefs.settings
    override suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    override suspend fun setDynamicColor(enabled: Boolean) = prefs.setDynamicColor(enabled)
    override suspend fun setRemindersEnabled(enabled: Boolean) = prefs.setRemindersEnabled(enabled)
}
