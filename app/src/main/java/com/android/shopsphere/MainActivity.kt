package com.android.shopsphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.android.shopsphere.core.designsystem.theme.ShopSphereTheme
import com.android.shopsphere.core.navigation.ShopSphereNavHost

// The single Activity of the app. Every screen is a composable inside it (single-activity architecture).
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Attach the system splash screen (Theme.ShopSphere.Starting) and let it dismiss
        // as soon as Compose draws its first frame. Must run before super.onCreate().
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Draw behind the status/navigation bars; Compose insets handle the padding.
        enableEdgeToEdge()
        // Replace the XML layout with a Compose tree.
        setContent {
            // Provide colors, typography and shapes to every composable below.
            ShopSphereTheme {
                // Surface paints the themed background color and sets the content color.
                Surface(modifier = Modifier.fillMaxSize()) {
                    // The navigation graph decides which screen is shown.
                    ShopSphereNavHost()
                }
            }
        }
    }
}
