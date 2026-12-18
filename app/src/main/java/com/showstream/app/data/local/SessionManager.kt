package com.showstream.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

// Guarda la sesión del usuario con DataStore
class SessionManager(context: Context) {

    private val dataStore = context.applicationContext.sessionDataStore

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val EMAIL = stringPreferencesKey("email")
    }

    val isLoggedIn: Flow<Boolean> = dataStore.data.map { prefs ->
        !prefs[Keys.TOKEN].isNullOrEmpty()
    }

    suspend fun saveSession(email: String, token: String) {
        dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.EMAIL] = email
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }
}
