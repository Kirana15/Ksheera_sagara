package com.example.ksheera_sagara.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ksheera_sagara.R
@Composable
fun AddChoiceDialog(
    onDismiss: () -> Unit,
    onAddMilk: () -> Unit,
    onAddExpense: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 22.dp)
                .clickable(enabled = false) {}
        ) {
            AddChoiceCard(
                title = stringResource(R.string.add_milk_income),
                        subtitle = stringResource(R.string.record_daily_supply),
                icon = Icons.Default.LocalDrink,
                iconBg = Color(0xFFEAF2FF),
                iconTint = Color(0xFF2F6BFF),
                onClick = onAddMilk
            )

            Spacer(modifier = Modifier.height(14.dp))

            AddChoiceCard(
                title = stringResource(R.string.add_expense_title),
                        subtitle = stringResource(R.string.fodder_meds_labor),
                icon = Icons.Default.AccountBalanceWallet,
                iconBg = Color(0xFFFFF1D9),
                iconTint = Color(0xFFFFA000),
                onClick = onAddExpense
            )
        }
    }
}

@Composable
private fun AddChoiceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(28.dp))
            .clickable { onClick() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(iconBg, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF24324A)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF97A6C0)
            )
        }
    }
}