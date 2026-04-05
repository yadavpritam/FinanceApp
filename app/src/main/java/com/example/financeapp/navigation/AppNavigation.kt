package com.example.financeapp.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.ui.screens.AddTransactionScreen
import com.example.financeapp.ui.screens.DashboardScreen
import com.example.financeapp.ui.screens.GoalsScreen
import com.example.financeapp.ui.screens.HistoryScreen
import com.example.financeapp.ui.screens.TrendsScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {

        composable(Screen.Home.route) {
            DashboardScreen(navController)
        }

        composable(Screen.Add.route) {
            AddTransactionScreen(navController)
        }

        composable(Screen.History.route) {
            HistoryScreen(navController)
        }

        composable("add/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toLong()
            AddTransactionScreen(
                navController = navController,
                transactionId = id
            )
        }

        composable(Screen.Trends.route) {
            TrendsScreen(navController)
        }

        composable(Screen.Goals.route) {
            GoalsScreen(navController)
        }
    }
}