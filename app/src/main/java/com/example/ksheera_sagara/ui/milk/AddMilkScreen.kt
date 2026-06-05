package com.example.ksheera_sagara.ui.milk

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.ksheera_sagara.R
import com.example.ksheera_sagara.components.BottomNavBar
import com.example.ksheera_sagara.components.CowChip
import com.example.ksheera_sagara.components.ToggleSwitch
import com.example.ksheera_sagara.data.local.database.DatabaseProvider
import com.example.ksheera_sagara.data.local.entity.MilkEntry
import com.example.ksheera_sagara.data.repository.CowRepository
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import com.example.ksheera_sagara.data.repository.MilkRepository
import com.example.ksheera_sagara.data.repository.UserProfileRepository
import com.example.ksheera_sagara.navigation.Routes
import com.example.ksheera_sagara.theme.AppTheme
import com.example.ksheera_sagara.viewmodel.MilkViewModel
import com.example.ksheera_sagara.viewmodel.AppViewModelFactory
import com.example.ksheera_sagara.viewmodel.CowViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMilkScreen(
    navController: NavController,
    viewModel: AddMilkViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val database = remember { DatabaseProvider.getDatabase(context) }
    val milkRepository = remember { MilkRepository(database.milkDao()) }
    val expenseRepository = remember { ExpenseRepository(database.expenseDao()) }
    val cowRepository = remember { CowRepository(database.cowDao()) }
    val userProfileRepository = remember { UserProfileRepository(database.userProfileDao()) }

    val factory = remember {
        AppViewModelFactory(
            milkRepository = milkRepository,
            expenseRepository = expenseRepository,
            cowRepository = cowRepository,
            userProfileRepository = userProfileRepository
        )
    }

    val milkDbViewModel: MilkViewModel = viewModel(factory = factory)
    val cowViewModel: CowViewModel = viewModel(factory = factory)

    val cows by cowViewModel.cows.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }
    var showAddCowDialog by remember { mutableStateOf(false) }
    var newCowName by remember { mutableStateOf("") }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val calendar = Calendar.getInstance().apply { timeInMillis = millis }
                        val day = calendar.get(Calendar.DAY_OF_MONTH)
                        val month = calendar.get(Calendar.MONTH) + 1
                        val year = calendar.get(Calendar.YEAR)
                        viewModel.onDateSelected("%02d-%02d-%04d".format(day, month, year))
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showAddCowDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddCowDialog = false
                newCowName = ""
            },
            title = {
                Text(stringResource(R.string.add_cow))
            },
            text = {
                OutlinedTextField(
                    value = newCowName,
                    onValueChange = { newCowName = it },
                    placeholder = { Text(stringResource(R.string.enter_cow_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        cowViewModel.addCow(newCowName)
                        newCowName = ""
                        showAddCowDialog = false
                    }
                ) {
                    Text(stringResource(R.string.save_entry))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        newCowName = ""
                        showAddCowDialog = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                onHome = { navController.popBackStack() },
                onAdd = { },
                onReports = { navController.navigate(Routes.REPORT)},
                onTips = { },
                onSettings = {navController.navigate(Routes.SETTINGS) }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .padding(bottom = 110.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = Color(0xFF1F2937)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = stringResource(R.string.add_milk_entry),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            ToggleSwitch(
                selected = state.selectedSession,
                onSelect = viewModel::selectSession
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(

                            text = stringResource(R.string.select_cow),

                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF8AA0C1),
                    style = MaterialTheme.typography.labelLarge
                )

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(Color(0xFFEAF2EC), CircleShape)
                        .clickable { showAddCowDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.add_cow),
                        tint = Color(0xFF2E7D5A),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                cows.forEach { cow ->
                    CowChip(
                        name = cow.cowName,
                        isSelected = state.selectedCow == cow.cowName,
                        onClick = { viewModel.selectCow(cow.cowName) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.collection_date),

                    color = Color(0xFF8AA0C1),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
            ) {
                OutlinedTextField(
                    value = state.date,
                    onValueChange = { },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null
                            )
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFFE3EAF3),
                        unfocusedBorderColor = Color(0xFFE3EAF3),
                        focusedLeadingIconColor = Color(0xFF8AA0C1),
                        unfocusedLeadingIconColor = Color(0xFF8AA0C1),
                        focusedTrailingIconColor = Color(0xFF1F2937),
                        unfocusedTrailingIconColor = Color(0xFF1F2937)
                    )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel(  text = stringResource(R.string.liters_supplied))
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = state.liters,
                        onValueChange = viewModel::onLitersChange,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Opacity,
                                contentDescription = null
                            )
                        },
                        placeholder = { Text("0.0") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color(0xFFE3EAF3),
                            unfocusedBorderColor = Color(0xFFE3EAF3)
                        )
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel( text = stringResource(R.string.fat_percentage))
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = state.fat,
                        onValueChange = viewModel::onFatChange,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Text(
                                text = "%",
                                color = Color(0xFF8AA0C1),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        placeholder = { Text("0.0") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color(0xFFE3EAF3),
                            unfocusedBorderColor = Color(0xFFE3EAF3)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.total_amount_rupee),
                color = Color(0xFF8AA0C1),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = state.totalAmount,
                onValueChange = viewModel::onTotalAmountChange,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.CurrencyRupee,
                        contentDescription = null
                    )
                },
                placeholder = { Text("0.00") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                     focusedBorderColor = Color(0xFFE3EAF3),
                    unfocusedBorderColor = Color(0xFFE3EAF3)
                )
            )

            Spacer(modifier = Modifier.height(26.dp))
            val canSaveMilk =
                state.selectedCow.isNotBlank() &&
                        state.selectedSession.isNotBlank() &&
                        state.date.isNotBlank() &&
                        state.liters.isNotBlank() &&
                        state.fat.isNotBlank() &&
                        state.totalAmount.isNotBlank()
            val fillAllFieldsMsg = stringResource(R.string.please_fill_all_fields)
            Button(
                onClick = {

                    if (
                        state.selectedCow.isBlank() ||
                        state.date.isBlank() ||
                        state.selectedSession.isBlank() ||
                        state.liters.isBlank() ||
                        state.fat.isBlank() ||
                        state.totalAmount.isBlank()
                    ) {
                        Toast.makeText(
                            context,
                            fillAllFieldsMsg,
                            Toast.LENGTH_SHORT
                        ).show()

                        return@Button
                    }
                    val milkEntry = MilkEntry(
                        session = state.selectedSession,
                        cowName = state.selectedCow,
                        date = state.date.dateToLongOrCurrent(),
                        litreSupplied = state.liters.toDoubleOrNull() ?: 0.0,
                        fat = state.fat.toDoubleOrNull() ?: 0.0,
                        totalAmountReceived = state.totalAmount.toDoubleOrNull() ?: 0.0
                    )

                    milkDbViewModel.insertMilkEntry(milkEntry)
                    navController.popBackStack()
                },enabled = canSaveMilk,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canSaveMilk) Color(0xFF2E7D5A) else Color(0xFFDDE5DD),
                    disabledContainerColor = Color(0xFFDDE5DD),
                    contentColor = if (canSaveMilk) Color.White else Color(0xFF8AA0C1),
                    disabledContentColor = Color(0xFF8AA0C1)
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.save_entry),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = SolidColor(Color(0xFFE3EAF3))
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White
                )
            ) {
                Text(
                    text = stringResource(R.string.cancel),
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF8AA0C1)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

private fun String.dateToLongOrCurrent(): Long {
    return try {
        val parts = split("-")
        if (parts.size == 3) {
            val day = parts[0].toInt()
            val month = parts[1].toInt()
            val year = parts[2].toInt()

            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            calendar.timeInMillis
        } else {
            System.currentTimeMillis()
        }
    } catch (e: Exception) {
        System.currentTimeMillis()
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF8AA0C1),
        style = MaterialTheme.typography.labelLarge
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddMilkScreenPreview() {
    val navController = rememberNavController()
    AppTheme {
        AddMilkScreen(navController = navController)
    }
}