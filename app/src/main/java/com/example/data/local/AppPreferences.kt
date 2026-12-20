package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AiModelOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shortflow_prefs")

data class UserPrefs(
    val activeBrandId: String? = null,
    val selectedModel: AiModelOption = AiModelOption.HYDROGEN,
    val teleprompterSpeed: Float = 1.2f,
    val teleprompterFontSp: Float = 34f,
    val teleprompterMirror: Boolean = false
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_BRAND_ID = stringPreferencesKey("active_brand_id")
        val SELECTED_MODEL = stringPreferencesKey("selected_model_id")
        val TELE_SPEED = floatPreferencesKey("teleprompter_speed")
        val TELE_FONT = floatPreferencesKey("teleprompter_font_sp")
        val TELE_MIRROR = booleanPreferencesKey("teleprompter_mirror")
    }

    val prefs: Flow<UserPrefs> = context.dataStore.data.map { p ->
        UserPrefs(
            activeBrandId = p[Keys.ACTIVE_BRAND_ID],
            selectedModel = AiModelOption.fromId(p[Keys.SELECTED_MODEL]),
            teleprompterSpeed = p[Keys.TELE_SPEED] ?: 1.2f,
            teleprompterFontSp = p[Keys.TELE_FONT] ?: 34f,
            teleprompterMirror = p[Keys.TELE_MIRROR] ?: false
        )
    }

    suspend fun setActiveBrandId(id: String) {
        context.dataStore.edit { it[Keys.ACTIVE_BRAND_ID] = id }
    }

    suspend fun setSelectedModel(option: AiModelOption) {
        context.dataStore.edit { it[Keys.SELECTED_MODEL] = option.modelId }
    }

    suspend fun updateTeleprompter(speed: Float, fontSp: Float, mirror: Boolean) {
        context.dataStore.edit {
            it[Keys.TELE_SPEED] = speed
            it[Keys.TELE_FONT] = fontSp
            it[Keys.TELE_MIRROR] = mirror
        }
    }
}
