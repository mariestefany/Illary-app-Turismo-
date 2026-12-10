package com.illary.app.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class UserSession(
    val token: String? = null,
    val userId: Int? = null,
    val userName: String? = null,
    val userRole: String? = null,
) {
    val isLoggedIn: Boolean get() = !token.isNullOrBlank()
}

@Singleton
class SessionDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val TOKEN = stringPreferencesKey("jwt_token")
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_ROLE = stringPreferencesKey("user_role")
    }

    val sessionFlow: Flow<UserSession> = dataStore.data.map { prefs ->
        UserSession(
            token = prefs[Keys.TOKEN],
            userId = prefs[Keys.USER_ID],
            userName = prefs[Keys.USER_NAME],
            userRole = prefs[Keys.USER_ROLE],
        )
    }

    suspend fun getToken(): String? = dataStore.data.first()[Keys.TOKEN]

    suspend fun saveSession(token: String, userId: Int, userName: String, userRole: String) {
        dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.USER_ID] = userId
            prefs[Keys.USER_NAME] = userName
            prefs[Keys.USER_ROLE] = userRole
        }
    }

    suspend fun clearSession() {
        dataStore.edit { it.clear() }
    }
}
