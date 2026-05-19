package com.example.ksheera_sagara.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ToggleSwitch(
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFEFF3F7), RoundedCornerShape(18.dp))
            .padding(5.dp)
    ) {
        ToggleItem(
            text = "Morning",
            selected = selected,
            onSelect = onSelect,
            modifier = Modifier.weight(1f)
        )
        ToggleItem(
            text = "Evening",
            selected = selected,
            onSelect = onSelect,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ToggleItem(
    text: String,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier
) {
    val isSelected = text == selected

    Box(
        modifier = modifier
            .height(56.dp)
            .background(
                color = if (isSelected) Color.White else Color.Transparent,
                shape = RoundedCornerShape(15.dp)
            )
            .clickable { onSelect(text) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color(0xFF2E7D5A) else Color(0xFF6B7C93)
        )
    }
}