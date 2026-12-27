package com.damngocson.gonhanh

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore("gonhanh")

data class SavedData(
    val records: Map<String, Double> = emptyMap(),
    val history: List<HistoryEntry> = emptyList(),
)

class Store(private val context: Context) {
    private val historyKey = stringPreferencesKey("history")

    val data = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            val records = prefs.asMap().entries
                .filter { it.key.name.startsWith("record_") }
                .associate { it.key.name to (it.value as Double) }
            SavedData(records, parse(prefs))
        }

    /** Lưu lượt gõ (mới nhất đứng đầu). Trả về true nếu phá kỷ lục. */
    suspend fun save(result: GameResult): Boolean {
        var isRecord = false
        context.dataStore.edit { prefs ->
            val key = doublePreferencesKey(result.settings.recordKey)
            isRecord = result.wpm > (prefs[key] ?: 0.0)
            if (isRecord) prefs[key] = result.wpm
            val entry = HistoryEntry(result.finishedAt, result.settings, result.wpm, result.accuracy)
            prefs[historyKey] = encode((listOf(entry) + parse(prefs)).take(20))
        }
        return isRecord
    }

    suspend fun clearHistory() {
        context.dataStore.edit { it.remove(historyKey) }
    }

    private fun encode(list: List<HistoryEntry>) = JSONArray(list.map {
        JSONObject()
            .put("time", it.time)
            .put("lang", it.settings.language.name)
            .put("diff", it.settings.difficulty.name)
            .put("mode", it.settings.mode.name)
            .put("wpm", it.wpm)
            .put("acc", it.accuracy)
    }).toString()

    private fun parse(prefs: Preferences): List<HistoryEntry> = runCatching {
        val array = JSONArray(prefs[historyKey] ?: "[]")
        List(array.length()) { i ->
            val o = array.getJSONObject(i)
            val settings = Settings(
                Language.valueOf(o.getString("lang")),
                Difficulty.valueOf(o.getString("diff")),
                Mode.valueOf(o.getString("mode")),
            )
            HistoryEntry(o.getLong("time"), settings, o.getDouble("wpm"), o.getDouble("acc"))
        }
    }.getOrDefault(emptyList())
}
