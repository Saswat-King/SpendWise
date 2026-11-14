package com.kingstudio.spendwise.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.kingstudio.spendwise.data.model.InsightType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class InsightsCachePreference @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val RECENT_TYPES_KEY = stringPreferencesKey("insights_recent_types")
    }

    val recentTypes: Flow<Set<InsightType>> = dataStore.data.map { prefs ->
        prefs[RECENT_TYPES_KEY].orEmpty().split(",")
            .mapNotNull { name -> InsightType.entries.firstOrNull() { it.name == name } }
            .toSet()
    }

    suspend fun saveRecentTypes(types: List<InsightType>) {
        dataStore.edit { pref -> pref[RECENT_TYPES_KEY] = types.joinToString(",") {it.name} }
    }
}