package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wijhah_prefs")

data class UserPrefsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ARABIC,
    val userName: String = "",
    val userBio: String = "",
    val selectedCityKey: String = "makkah",
    val tasbeehCount: Int = 0,
    val tasbeehDailyTotal: Int = 0,
    val tasbeehPhraseIndex: Int = 0,
    val tasbeehTarget: Int = 33
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_BIO = stringPreferencesKey("user_bio")
        val CITY_KEY = stringPreferencesKey("city_key")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TASBEEH_DAILY_TOTAL = intPreferencesKey("tasbeeh_daily_total")
        val TASBEEH_DATE = stringPreferencesKey("tasbeeh_date")
        val TASBEEH_PHRASE_INDEX = intPreferencesKey("tasbeeh_phrase_index")
        val TASBEEH_TARGET = intPreferencesKey("tasbeeh_target")
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val preferencesFlow: Flow<UserPrefsState> = context.dataStore.data.map { prefs ->
        val savedDate = prefs[Keys.TASBEEH_DATE] ?: ""
        val isToday = savedDate == todayKey()
        UserPrefsState(
            themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] } ?: ThemeMode.SYSTEM,
            language = AppLanguage.entries.firstOrNull { it.name == prefs[Keys.LANGUAGE] } ?: AppLanguage.ARABIC,
            userName = prefs[Keys.USER_NAME] ?: "",
            userBio = prefs[Keys.USER_BIO] ?: "",
            selectedCityKey = prefs[Keys.CITY_KEY] ?: "makkah",
            tasbeehCount = prefs[Keys.TASBEEH_COUNT] ?: 0,
            tasbeehDailyTotal = if (isToday) (prefs[Keys.TASBEEH_DAILY_TOTAL] ?: 0) else 0,
            tasbeehPhraseIndex = prefs[Keys.TASBEEH_PHRASE_INDEX] ?: 0,
            tasbeehTarget = prefs[Keys.TASBEEH_TARGET] ?: 33
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun updateProfile(name: String, bio: String) {
        context.dataStore.edit {
            it[Keys.USER_NAME] = name.trim()
            it[Keys.USER_BIO] = bio.trim()
        }
    }

    suspend fun setCityKey(cityKey: String) {
        context.dataStore.edit { it[Keys.CITY_KEY] = cityKey }
    }

    suspend fun incrementTasbeeh() {
        val today = todayKey()
        context.dataStore.edit { prefs ->
            val currentCount = prefs[Keys.TASBEEH_COUNT] ?: 0
            val savedDate = prefs[Keys.TASBEEH_DATE] ?: ""
            val currentDaily = if (savedDate == today) (prefs[Keys.TASBEEH_DAILY_TOTAL] ?: 0) else 0
            prefs[Keys.TASBEEH_COUNT] = currentCount + 1
            prefs[Keys.TASBEEH_DAILY_TOTAL] = currentDaily + 1
            prefs[Keys.TASBEEH_DATE] = today
        }
    }

    suspend fun resetTasbeehCount() {
        context.dataStore.edit { it[Keys.TASBEEH_COUNT] = 0 }
    }

    suspend fun setTasbeehPhrase(index: Int) {
        context.dataStore.edit {
            it[Keys.TASBEEH_PHRASE_INDEX] = index
            it[Keys.TASBEEH_COUNT] = 0
        }
    }

    suspend fun setTasbeehTarget(target: Int) {
        context.dataStore.edit { it[Keys.TASBEEH_TARGET] = target }
    }
}
