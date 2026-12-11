package com.android.shopsphere.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.android.shopsphere.feature.auth.ui.LoginScreen
import com.android.shopsphere.feature.home.ui.HomeScreen
import com.android.shopsphere.feature.onboarding.ui.OnboardingRoute
import com.android.shopsphere.feature.splash.ui.StartDestination
import com.android.shopsphere.feature.splash.ui.SplashRoute

// The root navigation graph: maps each route to the composable that renders it.
@Composable
fun ShopSphereNavHost(
    modifier: Modifier = Modifier,
    // Default controller is remembered across recompositions; tests can pass their own.
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        // First screen shown when the app opens.
        startDestination = SplashRoute,
        modifier = modifier,
    ) {
        // composable<T>() registers a destination for the type-safe route T.
        composable<SplashRoute> {
            SplashRoute(
                // Translate the domain decision into a navigation route here, in the UI layer.
                onNavigate = { destination ->
                    val route: Any = when (destination) {
                        StartDestination.ONBOARDING -> OnboardingRoute
                        StartDestination.LOGIN -> LoginRoute
                        StartDestination.HOME -> HomeRoute
                    }
                    navController.navigate(route) {
                        // Remove the splash from the back stack so Back does not return to it.
                        popUpTo<SplashRoute> { inclusive = true }
                        // Avoid stacking duplicate copies of the same screen.
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<OnboardingRoute> {
            OnboardingRoute(
                onFinished = {
                    navController.navigate(LoginRoute) {
                        // Remove onboarding from the back stack so Back does not return to it.
                        popUpTo<OnboardingRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<LoginRoute> { LoginScreen() }
        composable<HomeRoute> { HomeScreen() }
    }
}
