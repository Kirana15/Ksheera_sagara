package com.example.ksheera_sagara.ui.expense

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ksheera_sagara.R
import com.example.ksheera_sagara.components.BottomNavBar
import com.example.ksheera_sagara.components.ExpenseCategoryChip
import com.example.ksheera_sagara.data.local.database.DatabaseProvider
import com.example.ksheera_sagara.data.local.entity.ExpenseEntry
import com.example.ksheera_sagara.data.repository.CowRepository
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import com.example.ksheera_sagara.data.repository.MilkRepository
import com.example.ksheera_sagara.data.repository.UserProfileRepository
import com.example.ksheera_sagara.navigation.Routes
import com.example.ksheera_sagara.viewmodel.AppViewModelFactory
import com.example.ksheera_sagara.viewmodel.ExpenseViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    navController: NavController,
    viewModel: AddExpenseViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val database = remember { DatabaseProvider.getDatabase(context) }
    val milkRepository = remember { MilkRepository(database.milkDao()) }
    val expenseRepository = remember { ExpenseRepository(database.expenseDao()) }
    val cowRepository = remember { CowRepository(database.cowDao()) }
    val userProfileRepository = remember {
        UserProfileRepository(database.userProfileDao())
    }
    val factory = remember {
        AppViewModelFactory(
            milkRepository = milkRepository,
            expenseRepository = expenseRepository,
            cowRepository = cowRepository,
            userProfileRepository = userProfileRepository
        )
    }

    val expenseViewModel: ExpenseViewModel = viewModel(factory = factory)

    var showDatePicker by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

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
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddCategoryDialog = false
                newCategoryName = ""
            },
            title = { Text(stringResource(R.string.add_category)) },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    placeholder = { Text(stringResource(R.string.enter_category_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = newCategoryName.trim()
                        if (trimmed.isNotBlank()) {
                            viewModel.selectCategory(trimmed)
                        }
                        newCategoryName = ""
                        showAddCategoryDialog = false
                    }
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        newCategoryName = ""
                        showAddCategoryDialog = false
                    }
                ) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFFF8FAFC),
        bottomBar = {
            BottomNavBar(
                onHome = { navController.popBackStack() },
                onAdd = { },
                onReports = { navController.navigate(Routes.REPORT)},
                onTips = { },
                onSettings = { navController.navigate(Routes.SETTINGS) }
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
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = Color(0xFF1F2937)
                    )
                }
                Text(
                    text = stringResource(R.string.add_expense_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(text = stringResource(R.string.category), color = Color(0xFF8AA0C1), fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                LazyRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.categories) { category ->
                        ExpenseCategoryChip(
                            text = category,
                            selected = state.selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) }
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color(0xFFEAF2EC), CircleShape)
                        .clickable { showAddCategoryDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.add_category), tint = Color(0xFF2E7D5A))
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(text = stringResource(R.string.expense_date), color = Color(0xFF8AA0C1), fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = state.selectedDate,
                onValueChange = { },
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                readOnly = true,
                enabled = false,
                leadingIcon = { Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null)
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Color.Black,
                    disabledContainerColor = Color.White,
                    disabledBorderColor = Color(0xFFE3EAF3),
                    disabledLeadingIconColor = Color(0xFF8AA0C1),
                    disabledTrailingIconColor = Color(0xFF1F2937)
                )
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(text = stringResource(R.string.amount_rupee), color = Color(0xFF8AA0C1), fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = state.amount,
                onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) viewModel.onAmountChange(it) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(imageVector = Icons.Default.CurrencyRupee, contentDescription = null) },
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

            Spacer(modifier = Modifier.height(22.dp))

            Text(text = stringResource(R.string.notes), color = Color(0xFF8AA0C1), fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = state.notes,
                onValueChange = { viewModel.onNotesChange(it) },
                modifier = Modifier.fillMaxWidth().height(140.dp),
                leadingIcon = { Icon(imageVector = Icons.AutoMirrored.Filled.Notes, contentDescription = null) },
                placeholder = { Text(stringResource(R.string.add_details_expense)) },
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

            Spacer(modifier = Modifier.height(28.dp))
            val canSaveExpense =
                state.selectedCategory.isNotBlank() &&
                        state.selectedDate.isNotBlank() &&
                        state.amount.isNotBlank()

            val fillAllFieldsMsg = stringResource(R.string.please_fill_all_fields)
            Button(
                onClick = {
                    if (
                        state.selectedCategory.isBlank() ||
                        state.selectedDate.isBlank() ||
                        state.amount.isBlank()
                    ) {
                        Toast.makeText(
                            context,
                            fillAllFieldsMsg,
                            Toast.LENGTH_SHORT
                        ).show()

                        return@Button
                    }
                    val expenseEntry = ExpenseEntry(
                        category = state.selectedCategory,
                        date = state.selectedDate.dateToLongOrCurrent(),
                        amount = state.amount.toDoubleOrNull() ?: 0.0,
                        notes = state.notes
                    )
                    expenseViewModel.insertExpenseEntry(expenseEntry)
                    navController.popBackStack()
                },
                enabled = canSaveExpense,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canSaveExpense) Color(0xFF2E7D5A) else Color(0xFFDDE5DD),
                    disabledContainerColor = Color(0xFFDDE5DD),
                    contentColor = if (canSaveExpense) Color.White else Color(0xFF8AA0C1),
                    disabledContentColor = Color(0xFF8AA0C1)
                )
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.save_expense), fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
            ) {
                Text(text = stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold, color = Color(0xFF8AA0C1))
            }
        }
    }
}

private fun String.dateToLongOrCurrent(): Long {
    return try {
        val parts = split("-")
        if (parts.size == 3) {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, parts[2].toInt())
                set(Calendar.MONTH, parts[1].toInt() - 1)
                set(Calendar.DAY_OF_MONTH, parts[0].toInt())
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
            }
            calendar.timeInMillis
        } else System.currentTimeMillis()
    } catch (e: Exception) { System.currentTimeMillis() }
}
