package com.example.financeapp.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Add : Screen("add")
    object History : Screen("history")
    object Trends : Screen("trends")
    object Goals : Screen("goals")
}