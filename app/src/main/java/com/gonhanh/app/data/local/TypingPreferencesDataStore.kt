package com.gonhanh.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gonhanh.app.data.model.Difficulty
import com.gonhanh.app.data.model.Language
import com.gonhanh.app.data.model.PracticeMode
import com.gonhanh.app.data.model.TypingConfig
import com.gonhanh.app.data.model.TypingHistoryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.typingDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gonhanh_preferences"
)

class TypingPreferencesDataStore(private val context: Context) {

    private val historyKey = stringPreferencesKey("typing_history_v1")

    private fun recordKey(config: TypingConfig): Preferences.Key<Double> {
        return doublePreferencesKey(
            "record_${config.language.name}_${config.difficulty.name}_${config.mode.name}"
        )
    }

    fun observeRecordWpm(config: TypingConfig): Flow<Double> {
        val key = recordKey(config)
        return context.typingDataStore.data.map { prefs ->
            prefs[key] ?: 0.0
        }
    }

    fun observeHistory(): Flow<List<TypingHistoryEntry>> {
        return context.typingDataStore.data.map { prefs ->
            parseHistory(prefs[historyKey])
        }
    }

    /**
     * Lưu kết quả mới vào lịch sử (giữ tối đa 20 lượt gần nhất)
     * và cập nhật kỷ lục nếu WPM cao hơn kỷ lục hiện tại.
     * Trả về cặp (isNewRecord, previousRecordWpm).
     */
    suspend fun saveSessionAndUpdateRecord(
        entry: TypingHistoryEntry
    ): Pair<Boolean, Double> {
        val config = TypingConfig(entry.language, entry.difficulty, entry.mode)
        val rKey = recordKey(config)
        var isNewRecord = false
        var previousRecord = 0.0

        context.typingDataStore.edit { prefs ->
            previousRecord = prefs[rKey] ?: 0.0
            if (entry.wpm > 0.0 && entry.wpm > previousRecord) {
                isNewRecord = true
                prefs[rKey] = entry.wpm
            }

            val currentList = parseHistory(prefs[historyKey]).toMutableList()
            currentList.add(0, entry)
            val trimmed = currentList.take(MAX_HISTORY_COUNT)
            prefs[historyKey] = serializeHistory(trimmed)
        }

        return isNewRecord to previousRecord
    }

    /**
     * Xóa toàn bộ lịch sử nhưng KHÔNG xóa kỷ lục.
     */
    suspend fun clearHistoryOnly() {
        context.typingDataStore.edit { prefs ->
            prefs.remove(historyKey)
        }
    }

    private fun parseHistory(raw: String?): List<TypingHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            val list = ArrayList<TypingHistoryEntry>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    TypingHistoryEntry(
                        id = obj.getString("id"),
                        timestampMillis = obj.getLong("timestampMillis"),
                        language = Language.valueOf(obj.getString("language")),
                        difficulty = Difficulty.valueOf(obj.getString("difficulty")),
                        mode = PracticeMode.valueOf(obj.getString("mode")),
                        wpm = obj.getDouble("wpm"),
                        cpm = obj.getDouble("cpm"),
                        accuracy = obj.getDouble("accuracy"),
                        errorRate = obj.getDouble("errorRate"),
                        durationMillis = obj.getLong("durationMillis")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeHistory(list: List<TypingHistoryEntry>): String {
        val array = JSONArray()
        list.forEach { entry ->
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("timestampMillis", entry.timestampMillis)
                put("language", entry.language.name)
                put("difficulty", entry.difficulty.name)
                put("mode", entry.mode.name)
                put("wpm", entry.wpm)
                put("cpm", entry.cpm)
                put("accuracy", entry.accuracy)
                put("errorRate", entry.errorRate)
                put("durationMillis", entry.durationMillis)
            }
            array.put(obj)
        }
        return array.toString()
    }

    companion object {
        const val MAX_HISTORY_COUNT = 20
    }
}
