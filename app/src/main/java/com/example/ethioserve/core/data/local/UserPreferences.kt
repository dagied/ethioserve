package com.example.ethioserve.core.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPrefsDataStore by preferencesDataStore(name = "ethioserve_user_prefs")

@Singleton
open class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context?
) {
    companion object {
        private val IS_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")
        private val ACTIVE_ROLE = stringPreferencesKey("active_role")
        private val LANGUAGE_CODE = stringPreferencesKey("language_code")
        private val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        private val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        private val LOGGED_IN_USER_NAME = stringPreferencesKey("logged_in_user_name")
        private val LOGGED_IN_USER_PHONE = stringPreferencesKey("logged_in_user_phone")
    }

    open val isOnboardingCompleted: Flow<Boolean>
        get() = context?.userPrefsDataStore?.data?.map {
            it[IS_ONBOARDING_COMPLETED] ?: false
        } ?: flowOf(false)

    open val activeRole: Flow<String>
        get() = context?.userPrefsDataStore?.data?.map {
            it[ACTIVE_ROLE] ?: "CUSTOMER"
        } ?: flowOf("CUSTOMER")

    open val languageCode: Flow<String>
        get() = context?.userPrefsDataStore?.data?.map {
            it[LANGUAGE_CODE] ?: "en"
        } ?: flowOf("en")

    open val isDarkMode: Flow<Boolean?>
        get() = context?.userPrefsDataStore?.data?.map {
            it[DARK_MODE_ENABLED]
        } ?: flowOf(null)

    open val loggedInUserId: Flow<String?>
        get() = context?.userPrefsDataStore?.data?.map {
            it[LOGGED_IN_USER_ID]
        } ?: flowOf(null)

    open val loggedInUserName: Flow<String?>
        get() = context?.userPrefsDataStore?.data?.map {
            it[LOGGED_IN_USER_NAME]
        } ?: flowOf(null)

    open val loggedInUserPhone: Flow<String?>
        get() = context?.userPrefsDataStore?.data?.map {
            it[LOGGED_IN_USER_PHONE]
        } ?: flowOf(null)

    open suspend fun setOnboardingCompleted(completed: Boolean) {
        context?.userPrefsDataStore?.edit { it[IS_ONBOARDING_COMPLETED] = completed }
    }

    open suspend fun setActiveRole(role: String) {
        context?.userPrefsDataStore?.edit { it[ACTIVE_ROLE] = role }
    }

    open suspend fun setLanguage(lang: String) {
        context?.userPrefsDataStore?.edit { it[LANGUAGE_CODE] = lang }
    }

    open suspend fun setDarkMode(enabled: Boolean) {
        context?.userPrefsDataStore?.edit { it[DARK_MODE_ENABLED] = enabled }
    }

    open suspend fun saveUserInfo(userId: String, name: String, phone: String, role: String) {
        context?.userPrefsDataStore?.edit {
            it[LOGGED_IN_USER_ID] = userId
            it[LOGGED_IN_USER_NAME] = name
            it[LOGGED_IN_USER_PHONE] = phone
            it[ACTIVE_ROLE] = role
        }
    }

    open suspend fun clearSession() {
        context?.userPrefsDataStore?.edit {
            it.remove(LOGGED_IN_USER_ID)
            it.remove(LOGGED_IN_USER_NAME)
            it.remove(LOGGED_IN_USER_PHONE)
        }
    }
}
