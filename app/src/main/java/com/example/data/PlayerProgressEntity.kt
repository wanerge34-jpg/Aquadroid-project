package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.i18n.AppLanguage
import com.example.model.MarineHomeTheme
import com.example.model.ThemeMode

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val aquaDrops: Int = 180,
    val bubbleCatchBest: Int = 0,
    val currentDashBest: Int = 0,
    val ecoBounceBest: Int = 0,
    val coralMemoryBest: Int = 0,
    val starRainBest: Int = 0,
    val bubbleRhythmBest: Int = 0,
    val totalEvolutions: Int = 0,
    val totalFeedings: Int = 0,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val ambientMusicEnabled: Boolean = true,
    val dynamicColorEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val worldTimeOffsetMs: Long = 0L,
    val hasCompletedStarterEgg: Boolean = false,
    val homeThemeId: String = MarineHomeTheme.CORAL_VILLA.id,
    val themeModeName: String = ThemeMode.LIGHT_AERO.name,
    val languageCode: String = AppLanguage.ES.code,
    val lastSavedAt: Long = System.currentTimeMillis()
) {
    val themeMode: ThemeMode
        get() = ThemeMode.entries.firstOrNull { it.name == themeModeName } ?: ThemeMode.LIGHT_AERO

    val language: AppLanguage
        get() = AppLanguage.fromCode(languageCode)

    val homeTheme: MarineHomeTheme
        get() = MarineHomeTheme.fromId(homeThemeId)

    fun currentWorldTimeMs(nowMs: Long = System.currentTimeMillis()): Long = nowMs + worldTimeOffsetMs
}
