package com.android.shopsphere.di

import com.android.shopsphere.core.datastore.DataStoreUserPreferencesDataSource
import com.android.shopsphere.core.datastore.UserPreferencesDataSource
import com.android.shopsphere.feature.onboarding.ui.OnboardingViewModel
import com.android.shopsphere.feature.splash.ui.SplashViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// Koin module: describes HOW to build each dependency. Classes only ask for interfaces,
// so swapping an implementation (e.g. a fake for tests) is a one-line change here.
// Split into per-feature modules once there are enough definitions to justify it.
val appModule = module {
    // `single` = one shared instance for the whole app (a singleton).
    // Bound to the interface so callers never depend on the DataStore class directly.
    single<UserPreferencesDataSource> { DataStoreUserPreferencesDataSource(androidContext()) }

    // `viewModel` = scoped to the screen's lifecycle, survives rotation; obtained with koinViewModel().
    // `get()` asks Koin to resolve the constructor parameter (UserPreferencesDataSource above).
    viewModel { SplashViewModel(preferences = get()) }
    viewModel { OnboardingViewModel(preferences = get()) }
}
