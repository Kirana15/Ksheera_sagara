package com.example.ksheera_sagara.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.ksheera_sagara.ui.splashscreen.SplashScreen
import com.example.ksheera_sagara.ui.activity.ActivityHistoryScreen
import com.example.ksheera_sagara.ui.expense.AddExpenseScreen
import com.example.ksheera_sagara.ui.home.HomeScreen

import com.example.ksheera_sagara.ui.milk.AddMilkScreen
import com.example.ksheera_sagara.ui.profile.ProfileScreen

import com.example.ksheera_sagara.ui.report.ReportScreen
import com.example.ksheera_sagara.ui.settings.SettingsScreen

@Composable
fun AppNavigation(
    darkTheme: Boolean,
    onDarkModeToggle: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {

        composable(Routes.SPLASH) {
            SplashScreen(navController)
        }






        composable(Routes.HOME) {
            HomeScreen(navController)
        }
        composable(Routes.ADD_EXPENSE) {
            AddExpenseScreen(navController)
        }
        composable(Routes.ADD_MILK) {
            AddMilkScreen(navController)
        }
        composable(Routes.PROFILE) {
            ProfileScreen(navController)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                navController = navController,
                darkTheme = darkTheme,
                onDarkModeToggle = onDarkModeToggle
            )
        }
        composable(Routes.ACTIVITY_HISTORY) {
            ActivityHistoryScreen(navController)
        }

        composable(Routes.REPORT) {
            ReportScreen(navController)
        }
    }
}