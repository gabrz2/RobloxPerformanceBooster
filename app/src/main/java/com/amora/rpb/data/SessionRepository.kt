package com.amora.rpb.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import java.text.DateFormat
import java.util.Date

private val Context.sessionStore by preferencesDataStore(name = "rpb_sessions")

data class SessionRecord(val durationMs: Long, val finishedAt: String)

class SessionRepository(private val context: Context) {
    private val historyKey = stringPreferencesKey("history")
    val sessions = context.sessionStore.data.map { preferences ->
        preferences[historyKey].orEmpty().lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split("|", limit = 2)
                val duration = parts.getOrNull(0)?.toLongOrNull()
                val timestamp = parts.getOrNull(1)?.toLongOrNull()
                if (duration != null && timestamp != null) {
                    SessionRecord(duration, DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(timestamp)))
                } else null
            }.toList()
    }

    suspend fun addSession(durationMs: Long) {
        if (durationMs < 1000L) return
        context.sessionStore.edit { preferences ->
            val previous = preferences[historyKey].orEmpty().lineSequence().filter { it.isNotBlank() }.toList()
            preferences[historyKey] = (listOf("$durationMs|${System.currentTimeMillis()}") + previous).take(10).joinToString("\n")
        }
    }
}
