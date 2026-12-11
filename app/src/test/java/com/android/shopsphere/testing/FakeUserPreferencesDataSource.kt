package com.android.shopsphere.testing

import com.android.shopsphere.core.datastore.UserPreferencesDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// In-memory stand-in for DataStore so ViewModel tests run on the JVM without Android.
class FakeUserPreferencesDataSource(
    loggedIn: Boolean = false,
    onboardingCompleted: Boolean = false,
) : UserPreferencesDataSource {
    private val loggedInState = MutableStateFlow(loggedIn)
    override val isLoggedIn: Flow<Boolean> = loggedInState
    override suspend fun setLoggedIn(loggedIn: Boolean) {
        loggedInState.value = loggedIn
    }

    private val onboardingCompletedState = MutableStateFlow(onboardingCompleted)
    override val isOnboardingCompleted: Flow<Boolean> = onboardingCompletedState
    override suspend fun setOnboardingCompleted(completed: Boolean) {
        onboardingCompletedState.value = completed
    }
}
