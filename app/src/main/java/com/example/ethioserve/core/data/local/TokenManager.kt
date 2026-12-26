package com.example.ethioserve.core.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.tokenDataStore by preferencesDataStore(name = "ethioserve_secure_tokens")

@Singleton
open class TokenManager @Inject constructor(
    @ApplicationContext private val context: Context?
) {
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    }

    open val accessToken: Flow<String?>
        get() = context?.tokenDataStore?.data?.map { preferences ->
            preferences[ACCESS_TOKEN_KEY]
        } ?: flowOf(null)

    open val refreshToken: Flow<String?>
        get() = context?.tokenDataStore?.data?.map { preferences ->
            preferences[REFRESH_TOKEN_KEY]
        } ?: flowOf(null)

    open suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context?.tokenDataStore?.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    open suspend fun clearTokens() {
        context?.tokenDataStore?.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }
}
