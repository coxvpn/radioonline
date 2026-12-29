package ir.radioonline.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "radio_prefs")

/** Local storage for favorites, custom stations, last played station and last volume. */
class StationStore(context: Context) {

    private val appContext = context.applicationContext

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorites")
        val CUSTOM_STATIONS = stringPreferencesKey("custom_stations")
        val LAST_STATION = stringPreferencesKey("last_station_id")
        val VOLUME = floatPreferencesKey("volume")
    }

    val favorites: Flow<Set<String>> =
        appContext.dataStore.data.map { it[Keys.FAVORITES] ?: emptySet() }

    val customStations: Flow<List<Station>> =
        appContext.dataStore.data.map { decode(it[Keys.CUSTOM_STATIONS]) }

    val lastStationId: Flow<String?> =
        appContext.dataStore.data.map { it[Keys.LAST_STATION] }

    val volume: Flow<Float?> =
        appContext.dataStore.data.map { it[Keys.VOLUME] }

    suspend fun toggleFavorite(id: String) {
        appContext.dataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITES] ?: emptySet()).toMutableSet()
            if (!current.add(id)) current.remove(id)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun addCustomStation(name: String, url: String): Station {
        val station = Station(
            id = "custom_" + UUID.randomUUID().toString().take(8),
            name = name,
            url = url,
            category = StationCategory.CUSTOM,
            description = "ایستگاه افزوده‌شده",
            isCustom = true
        )
        appContext.dataStore.edit { prefs ->
            val list = decode(prefs[Keys.CUSTOM_STATIONS]) + station
            prefs[Keys.CUSTOM_STATIONS] = encode(list)
        }
        return station
    }

    suspend fun removeCustomStation(id: String) {
        appContext.dataStore.edit { prefs ->
            val remaining = decode(prefs[Keys.CUSTOM_STATIONS]).filterNot { it.id == id }
            prefs[Keys.CUSTOM_STATIONS] = encode(remaining)
            val favs = (prefs[Keys.FAVORITES] ?: emptySet()).toMutableSet()
            favs.remove(id)
            prefs[Keys.FAVORITES] = favs
            if (prefs[Keys.LAST_STATION] == id) prefs.remove(Keys.LAST_STATION)
        }
    }

    suspend fun setLastStation(id: String?) {
        appContext.dataStore.edit { prefs ->
            if (id == null) prefs.remove(Keys.LAST_STATION) else prefs[Keys.LAST_STATION] = id
        }
    }

    suspend fun setVolume(value: Float) {
        appContext.dataStore.edit { prefs ->
            prefs[Keys.VOLUME] = value.coerceIn(0f, 1f)
        }
    }

    private fun encode(list: List<Station>): String {
        val array = JSONArray()
        list.forEach { station ->
            array.put(
                JSONObject()
                    .put("id", station.id)
                    .put("name", station.name)
                    .put("url", station.url)
            )
        }
        return array.toString()
    }

    private fun decode(raw: String?): List<Station> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val id = obj.optString("id")
                val name = obj.optString("name")
                val url = obj.optString("url")
                if (id.isBlank() || name.isBlank() || url.isBlank()) {
                    null
                } else {
                    Station(
                        id = id,
                        name = name,
                        url = url,
                        category = StationCategory.CUSTOM,
                        description = "ایستگاه افزوده‌شده",
                        isCustom = true
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
