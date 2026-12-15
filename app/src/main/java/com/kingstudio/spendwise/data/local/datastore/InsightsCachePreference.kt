package com.kingstudio.spendwise.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.kingstudio.spendwise.data.model.InsightType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import javax.inject.Inject
import java.security.MessageDigest

class InsightsCachePreference @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val RECENT_TYPES_KEY = stringPreferencesKey("insights_recent_types")
        private val AI_TEXTS_KEY = stringPreferencesKey("insights_ai_texts")
        private const val MAX_AI_TEXTS = 16
    }


    fun keyFor(source: String) =
            MessageDigest.getInstance("SHA-256").digest(source.toByteArray())
                .joinToString("") { "%02x".format(it) }.take(16)

    val recentTypes: Flow<Set<InsightType>> = dataStore.data.map { prefs ->
        prefs[RECENT_TYPES_KEY].orEmpty().split(",")
            .mapNotNull { name -> InsightType.entries.firstOrNull() { it.name == name } }
            .toSet()
    }

    suspend fun saveRecentTypes(types: List<InsightType>) {
        dataStore.edit { pref -> pref[RECENT_TYPES_KEY] = types.joinToString(",") {it.name} }
    }


    suspend fun aiTexts(): Map<String, String> {
        val raw = dataStore.data.first()[AI_TEXTS_KEY] ?: return emptyMap()
        return try {
            val json  = JSONObject(raw)
            json.keys().asSequence().associateWith { json.getString(it) }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    suspend fun saveAiTexts(texts: Map<String, String>) {
        val json = JSONObject()
        texts.entries.toList().takeLast(MAX_AI_TEXTS).forEach { json.put(it.key, it.value) }
        dataStore.edit { prefs -> prefs[AI_TEXTS_KEY] = json.toString() }
    }
}