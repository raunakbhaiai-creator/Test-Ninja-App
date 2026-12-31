package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.testNinjaStore by preferencesDataStore(name = "test_ninja_prefs")

class LocalPrefs(private val context: Context) {
    private val keyThemePreset = stringPreferencesKey("theme_preset_id")
    private val keyExamTitle = stringPreferencesKey("exam_title")
    private val keyExamEpoch = longPreferencesKey("exam_target_epoch")
    private val keyNotification = stringPreferencesKey("notification_text")
    private val keyLanguage = stringPreferencesKey("exam_language")
    private val keyLastEmail = stringPreferencesKey("last_email")
    private val keyLocalPhotoUri = stringPreferencesKey("local_photo_uri")

    val appSettingsFlow: Flow<AppSettings> = context.testNinjaStore.data.map { prefs ->
        AppSettings(
            themePresetId = prefs[keyThemePreset] ?: "gold_cyber",
            examTitle = prefs[keyExamTitle] ?: "SSC CGL Tier-I Grand Mock",
            examTargetEpochMillis = prefs[keyExamEpoch]
                ?: (System.currentTimeMillis() + (14L * 86_400_000L) + (7L * 3_600_000L) + (42L * 60_000L)),
            notificationText = prefs[keyNotification]
                ?: "Welcome to TEST NINJA by Subhash Gupta • New Live Mock Tests updated weekly!"
        )
    }

    val languageFlow: Flow<ExamLanguage> = context.testNinjaStore.data.map { prefs ->
        if (prefs[keyLanguage] == ExamLanguage.HINDI.code) ExamLanguage.HINDI else ExamLanguage.ENGLISH
    }

    val lastEmailFlow: Flow<String> = context.testNinjaStore.data.map { prefs ->
        prefs[keyLastEmail] ?: ""
    }

    val localPhotoUriFlow: Flow<String> = context.testNinjaStore.data.map { prefs ->
        prefs[keyLocalPhotoUri] ?: ""
    }

    suspend fun saveAppSettings(settings: AppSettings) {
        context.testNinjaStore.edit { prefs ->
            prefs[keyThemePreset] = settings.themePresetId
            prefs[keyExamTitle] = settings.examTitle
            prefs[keyExamEpoch] = settings.examTargetEpochMillis
            prefs[keyNotification] = settings.notificationText
        }
    }

    suspend fun saveLanguage(language: ExamLanguage) {
        context.testNinjaStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }

    suspend fun saveLastEmail(email: String) {
        context.testNinjaStore.edit { prefs ->
            prefs[keyLastEmail] = email
        }
    }

    suspend fun saveLocalPhotoUri(uri: String) {
        context.testNinjaStore.edit { prefs ->
            prefs[keyLocalPhotoUri] = uri
        }
    }
}
