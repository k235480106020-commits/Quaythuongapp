package com.phanvanhai.luckywheel.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.phanvanhai.luckywheel.model.AppSettings
import com.phanvanhai.luckywheel.model.DefaultPrizes
import com.phanvanhai.luckywheel.model.Prize
import com.phanvanhai.luckywheel.model.SpinHistoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.luckyWheelDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lucky_wheel_prefs"
)

data class StoredState(
    val prizes: List<Prize>,
    val history: List<SpinHistoryItem>,
    val settings: AppSettings,
    val initialized: Boolean,
    val recoveryMessage: String? = null
)

/**
 * Lớp lưu trữ cục bộ (Offline) bằng Jetpack DataStore Preferences + org.json.
 * Không cần Internet, không cần server, xử lý an toàn khi dữ liệu lỗi.
 */
class LuckyWheelRepository(private val context: Context) {

    private object Keys {
        val INITIALIZED = booleanPreferencesKey("initialized")
        val PRIZES_JSON = stringPreferencesKey("prizes_json")
        val HISTORY_JSON = stringPreferencesKey("history_json")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val CONFETTI_ENABLED = booleanPreferencesKey("confetti_enabled")
        val ALLOW_REPEAT = booleanPreferencesKey("allow_repeat")
    }

    val stateFlow: Flow<StoredState> = context.luckyWheelDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val initialized = prefs[Keys.INITIALIZED] ?: false
            val settings = AppSettings(
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                confettiEnabled = prefs[Keys.CONFETTI_ENABLED] ?: true,
                allowRepeat = prefs[Keys.ALLOW_REPEAT] ?: true
            )

            var recoveryMessage: String? = null

            val prizes = if (!initialized) {
                DefaultPrizes.createSampleList()
            } else {
                parsePrizes(prefs[Keys.PRIZES_JSON]).getOrElse {
                    recoveryMessage = "Dữ liệu phần thưởng bị lỗi, đã khôi phục danh sách mẫu."
                    DefaultPrizes.createSampleList()
                }
            }

            val history = parseHistory(prefs[Keys.HISTORY_JSON]).getOrElse {
                recoveryMessage = recoveryMessage ?: "Dữ liệu lịch sử bị lỗi, đã đặt lại an toàn."
                emptyList()
            }

            StoredState(
                prizes = prizes,
                history = history,
                settings = settings,
                initialized = initialized,
                recoveryMessage = recoveryMessage
            )
        }

    suspend fun ensureInitialized() {
        context.luckyWheelDataStore.edit { prefs ->
            if (prefs[Keys.INITIALIZED] != true) {
                val sample = DefaultPrizes.createSampleList()
                prefs[Keys.INITIALIZED] = true
                prefs[Keys.PRIZES_JSON] = encodePrizes(sample)
                prefs[Keys.HISTORY_JSON] = encodeHistory(emptyList())
                prefs[Keys.SOUND_ENABLED] = true
                prefs[Keys.CONFETTI_ENABLED] = true
                prefs[Keys.ALLOW_REPEAT] = true
            }
        }
    }

    suspend fun savePrizes(prizes: List<Prize>) {
        context.luckyWheelDataStore.edit { prefs ->
            prefs[Keys.INITIALIZED] = true
            prefs[Keys.PRIZES_JSON] = encodePrizes(prizes)
        }
    }

    suspend fun saveHistory(history: List<SpinHistoryItem>) {
        context.luckyWheelDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = encodeHistory(history)
        }
    }

    suspend fun saveSpinOutcome(
        updatedPrizes: List<Prize>,
        updatedHistory: List<SpinHistoryItem>
    ) {
        context.luckyWheelDataStore.edit { prefs ->
            prefs[Keys.INITIALIZED] = true
            prefs[Keys.PRIZES_JSON] = encodePrizes(updatedPrizes)
            prefs[Keys.HISTORY_JSON] = encodeHistory(updatedHistory)
        }
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.luckyWheelDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = settings.soundEnabled
            prefs[Keys.CONFETTI_ENABLED] = settings.confettiEnabled
            prefs[Keys.ALLOW_REPEAT] = settings.allowRepeat
        }
    }

    private fun encodePrizes(prizes: List<Prize>): String {
        val array = JSONArray()
        prizes.forEach { prize ->
            val obj = JSONObject()
            obj.put("id", prize.id)
            obj.put("name", prize.name)
            if (prize.quantity != null) obj.put("quantity", prize.quantity)
            if (prize.remainingQuantity != null) obj.put("remainingQuantity", prize.remainingQuantity)
            array.put(obj)
        }
        return array.toString()
    }

    private fun parsePrizes(raw: String?): Result<List<Prize>> = runCatching {
        if (raw.isNullOrBlank()) return@runCatching emptyList()
        val array = JSONArray(raw)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val quantity = if (obj.has("quantity") && !obj.isNull("quantity")) {
                    obj.getInt("quantity").coerceAtLeast(0)
                } else {
                    null
                }
                val remaining = if (obj.has("remainingQuantity") && !obj.isNull("remainingQuantity")) {
                    obj.getInt("remainingQuantity").coerceAtLeast(0)
                } else {
                    quantity
                }
                add(
                    Prize(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        quantity = quantity,
                        remainingQuantity = remaining
                    )
                )
            }
        }
    }

    private fun encodeHistory(items: List<SpinHistoryItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("spinOrder", item.spinOrder)
            obj.put("prizeName", item.prizeName)
            obj.put("timestampMillis", item.timestampMillis)
            obj.put("status", item.status)
            array.put(obj)
        }
        return array.toString()
    }

    private fun parseHistory(raw: String?): Result<List<SpinHistoryItem>> = runCatching {
        if (raw.isNullOrBlank()) return@runCatching emptyList()
        val array = JSONArray(raw)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    SpinHistoryItem(
                        id = obj.getString("id"),
                        spinOrder = obj.getInt("spinOrder"),
                        prizeName = obj.getString("prizeName"),
                        timestampMillis = obj.getLong("timestampMillis"),
                        status = obj.optString("status", "Đã trao")
                    )
                )
            }
        }
    }
}
