package com.android.shopsphere.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Small key-value settings that survive process death: session flag, onboarding flag, theme.
// Anything relational (cart, wishlist, orders) belongs in Room instead.
interface UserPreferencesDataSource {
    // A Flow so the UI can react whenever the value changes (e.g. after login/logout).
    val isLoggedIn: Flow<Boolean>
    // `suspend` because writing to disk is asynchronous.
    suspend fun setLoggedIn(loggedIn: Boolean)
    // True once the user has skipped or finished onboarding, so it is only shown once.
    val isOnboardingCompleted: Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)
}

// Creates ONE DataStore file ("user_preferences.preferences_pb") for the whole process.
// Declared top-level so it is never instantiated twice, which DataStore forbids.
private val Context.userPreferencesStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences",
)

class DataStoreUserPreferencesDataSource(context: Context) : UserPreferencesDataSource {

    // Use the application context so the DataStore does not hold onto an Activity.
    private val dataStore = context.applicationContext.userPreferencesStore

    // `data` emits the whole Preferences map; `map` picks out just our key, defaulting to false.
    override val isLoggedIn: Flow<Boolean> =
        dataStore.data.map { preferences -> preferences[Keys.IS_LOGGED_IN] ?: false }

    // `edit` runs a transaction: read, mutate, write atomically.
    override suspend fun setLoggedIn(loggedIn: Boolean) {
        dataStore.edit { preferences -> preferences[Keys.IS_LOGGED_IN] = loggedIn }
    }

    override val isOnboardingCompleted: Flow<Boolean> =
        dataStore.data.map { preferences -> preferences[Keys.IS_ONBOARDING_COMPLETED] ?: false }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences -> preferences[Keys.IS_ONBOARDING_COMPLETED] = completed }
    }

    // Typed keys: the key name is stored in the file, so never rename it casually.
    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")
    }
}
