package com.android.shopsphere

import android.app.Application
import com.android.shopsphere.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

// Registered in AndroidManifest (android:name). Created once, before any Activity, so it is
// the right place to boot app-wide services such as dependency injection.
class ShopSphereApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Start the Koin DI container so ViewModels, repositories, etc. can be injected anywhere.
        startKoin {
            // Log Koin activity (module loading, resolution) to Logcat; useful while learning.
            androidLogger()
            // Give Koin the Application context so modules can request `androidContext()`.
            androidContext(this@ShopSphereApplication)
            // Register the definitions Koin can create.
            modules(appModule)
        }
    }
}
