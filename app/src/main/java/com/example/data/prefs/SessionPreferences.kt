package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.rasoiDataStore by preferencesDataStore(name = "rasoi_user_prefs")

data class UserSessionState(
    val isLoggedIn: Boolean = false,
    val chefName: String = "",
    val chefEmail: String = "",
    val language: AppLanguage = AppLanguage.ENGLISH
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val CHEF_NAME = stringPreferencesKey("chef_name")
        val CHEF_EMAIL = stringPreferencesKey("chef_email")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
    }

    val sessionFlow: Flow<UserSessionState> = context.rasoiDataStore.data.map { prefs ->
        UserSessionState(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            chefName = prefs[Keys.CHEF_NAME].orEmpty(),
            chefEmail = prefs[Keys.CHEF_EMAIL].orEmpty(),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE])
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.rasoiDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun signIn(name: String, email: String) {
        context.rasoiDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.CHEF_NAME] = name.trim()
            prefs[Keys.CHEF_EMAIL] = email.trim()
        }
    }

    suspend fun signOut() {
        context.rasoiDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
        }
    }
}
