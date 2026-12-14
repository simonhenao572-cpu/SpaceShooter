package com.example.game3231102.Game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game3231102.Game.model.GameRecord
import kotlinx.coroutines.flow.first

/** Un solo DataStore para toda la app (así lo recomienda Android). */
private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "space_shooter")

/**
 * Guarda y consulta los resultados en el teléfono con DataStore (HU-12 T03, T04 y T05).
 * También guarda la configuración de audio (HU-11 T06) para que se recuerde.
 */
class RecordRepository(context: Context) {

    private val dataStore = context.applicationContext.gameDataStore

    /** Todas las partidas guardadas. */
    suspend fun loadRecords(): List<GameRecord> =
        RecordCodec.decode(dataStore.data.first()[RECORDS_KEY])

    /** Agrega una partida y conserva solo las [MAX_RECORDS] más recientes. */
    suspend fun saveRecord(record: GameRecord) {
        dataStore.edit { prefs ->
            val current = RecordCodec.decode(prefs[RECORDS_KEY])
            val updated = (current + record).sortedBy { it.dateMillis }.takeLast(MAX_RECORDS)
            prefs[RECORDS_KEY] = RecordCodec.encode(updated)
        }
    }

    suspend fun clearRecords() {
        dataStore.edit { it.remove(RECORDS_KEY) }
    }

    suspend fun loadAudioSettings(): Pair<Boolean, Boolean> {
        val prefs = dataStore.data.first()
        return (prefs[MUSIC_KEY] ?: true) to (prefs[EFFECTS_KEY] ?: true)
    }

    suspend fun saveAudioSettings(music: Boolean, effects: Boolean) {
        dataStore.edit {
            it[MUSIC_KEY] = music
            it[EFFECTS_KEY] = effects
        }
    }

    companion object {
        const val MAX_RECORDS = 50
        private val RECORDS_KEY = stringPreferencesKey("records")
        private val MUSIC_KEY = booleanPreferencesKey("music_enabled")
        private val EFFECTS_KEY = booleanPreferencesKey("effects_enabled")
    }
}
