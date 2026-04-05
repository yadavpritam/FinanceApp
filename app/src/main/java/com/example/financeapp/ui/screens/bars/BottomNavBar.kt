package com.example.financeapp.ui.screens.bars

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.financeapp.navigation.Screen

@Composable
fun BottomNavBar(navController: NavController) {

    val currentRoute = navController.currentBackStackEntry?.destination?.route

    NavigationBar {

        NavigationBarItem(
            selected = currentRoute == Screen.Home.route,
            onClick = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.History.route,
            onClick = {
                navController.navigate(Screen.History.route) {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.List, null) },
            label = { Text("History") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Add.route,
            onClick = {
                navController.navigate(Screen.Add.route) {
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.AddCircle, null) },
            label = { Text("Add") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Trends.route,
            onClick = {
                navController.navigate(Screen.Trends.route) {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.ShowChart, null) },
            label = { Text("Trends") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Goals.route,
            onClick = {
                navController.navigate(Screen.Goals.route) {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.Flag, null) },
            label = { Text("Goals") }
        )
    }
}