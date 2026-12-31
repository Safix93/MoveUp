package com.moveup.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.moveup.app.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    /** Muscles choisis pour le coach ("chest,back"), vide = coach non configuré. */
    val coachMuscles: String = "",
    /** Séances par semaine prévues par le coach. */
    val coachDays: Int = 3,
    /** Durée visée d'une séance, en minutes. */
    val coachMinutes: Int = 90,
    /** Séances perso (voir Routines.serialize). */
    val routines: String = "",
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val COACH_MUSCLES = stringPreferencesKey("coach_muscles")
        val COACH_DAYS = intPreferencesKey("coach_days")
        val COACH_MINUTES = intPreferencesKey("coach_minutes")
        val ROUTINES = stringPreferencesKey("routines")
    }

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            themeMode = p[Keys.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            language = p[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.SYSTEM,
            coachMuscles = p[Keys.COACH_MUSCLES] ?: "",
            coachDays = p[Keys.COACH_DAYS] ?: 3,
            coachMinutes = p[Keys.COACH_MINUTES] ?: 90,
            routines = p[Keys.ROUTINES] ?: "",
        )
    }

    suspend fun current(): Settings = settings.first()

    suspend fun setTheme(mode: ThemeMode) = context.dataStore.edit { it[Keys.THEME] = mode.name }
    suspend fun setLanguage(language: AppLanguage) = context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    suspend fun setRoutines(text: String) = context.dataStore.edit { it[Keys.ROUTINES] = text }

    suspend fun setCoach(muscles: String, days: Int, minutes: Int) = context.dataStore.edit {
        it[Keys.COACH_MUSCLES] = muscles
        it[Keys.COACH_DAYS] = days
        it[Keys.COACH_MINUTES] = minutes
    }
}
