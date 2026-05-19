package com.example.ksheera_sagara.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun DashboardCard(
    month: String,
    balance: String,
    income: String,
    expense: String,
    today: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2E7D5A), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {

        Text(
            "$month BALANCE",
            color = Color.White.copy(0.7f)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            balance,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row {
            StatBox("INCOME", income, Modifier.weight(1f))
            Spacer(modifier = Modifier.width(12.dp))
            StatBox("EXPENSE", expense, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Today's collection: $today",
            color = Color.White.copy(0.7f)
        )
    }
}

@Composable
private fun StatBox(
    title: String,
    value: String,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .background(Color.White.copy(0.15f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(title, color = Color.White.copy(0.7f))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold)
    }
}