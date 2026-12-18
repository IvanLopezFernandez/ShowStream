package com.showstream.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Fichero de DataStore "session" dentro de la carpeta privada de la app
private val Context.sessionDataStore by preferencesDataStore(name = "session")

/**
 * Guarda la sesión en local con DataStore (sustituto moderno de SharedPreferences).
 * Persiste hasta que se hace logout (clear) o se desinstala la app.
 */
class SessionManager(context: Context) {

    private val dataStore = context.applicationContext.sessionDataStore

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val EMAIL = stringPreferencesKey("email")
    }

    /** true si hay un token guardado. */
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
