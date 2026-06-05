package com.example.ksheera_sagara.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.example.ksheera_sagara.R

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
            label = { Text(text=stringResource(R.string.home))}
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
            label = { Text(text=stringResource(R.string.add))}
        )

       NavigationBarItem(
            selected = false,
            onClick = onReports,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.BarChart,
                    contentDescription = "Reports"
                )
            },
            label = { Text(text=stringResource(R.string.reports))}
        )



       NavigationBarItem(
            selected = false,
            onClick = onTips,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = "AI Tips"
                )
            },
            label = { Text(text=stringResource(R.string.ai_tips))}
        )



        NavigationBarItem(
            selected = false,
            onClick = onSettings,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings"
                )
            },
            label = { Text(text=stringResource(R.string.settings))}
        )
    }
}


