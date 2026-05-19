package com.example.ksheera_sagara.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun BottomNavBar(
    onHome: () -> Unit,
    onAdd: () -> Unit,
    onReports: () -> Unit,
    onTips: () -> Unit,
    onSettings: () -> Unit
) {

    NavigationBar(
        containerColor = Color.White
    ) {

        NavigationBarItem(
            selected = true,
            onClick = onHome,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text("HOME") }
        )

        NavigationBarItem(
            selected = false,
            onClick = onAdd,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.AddCircle,
                    contentDescription = "Add"
                )
            },
            label = { Text("ADD") }
        )

     /*   NavigationBarItem(
            selected = false,
            onClick = onReports,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.BarChart,
                    contentDescription = "Reports"
                )
            },
            label = { Text("REPORTS") }
        )

      */

     /*   NavigationBarItem(
            selected = false,
            onClick = onTips,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = "AI Tips"
                )
            },
            label = { Text("AI TIPS") }
        )

      */

        NavigationBarItem(
            selected = false,
            onClick = onSettings,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings"
                )
            },
            label = { Text("SETTINGS") }
        )
    }
}


enum class BottomNavItem {
    HOME,
    ADD,
    //REPORTS,
    //TIPS,
    SETTINGS
}