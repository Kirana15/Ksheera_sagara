package com.example.ksheera_sagara.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ksheera_sagara.data.local.entity.CowEntity
import com.example.ksheera_sagara.data.local.entity.MilkEntry
import com.example.ksheera_sagara.data.local.entity.UserProfileEntity
import com.example.ksheera_sagara.data.repository.CowRepository
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import com.example.ksheera_sagara.data.repository.MilkRepository
import com.example.ksheera_sagara.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class ProfileViewModel(
    private val cowRepository: CowRepository,
    private val milkRepository: MilkRepository,
    private val expenseRepository: ExpenseRepository,
    private val userProfileRepository: UserProfileRepository

) : ViewModel() {
    val profile: StateFlow<UserProfileEntity?> =
        userProfileRepository.observeProfile()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                null
            )
    private val _uiState = MutableStateFlow(ProfileUiState())

    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userProfileRepository.ensureDefaultProfile()
        }
    }

    private fun observeProfileData() {
        viewModelScope.launch {
            combine(
                cowRepository.getAllCows(),
                milkRepository.getAllMilkEntries()
            ) { cows, milkEntries ->

                val totalMilk = milkEntries.sumOf { it.litreSupplied }
                val totalEarnings = milkEntries.sumOf { it.totalAmountReceived }

                val cowCards = cows.map { cow ->
                    val cowEntries = milkEntries.filter { it.cowName == cow.cowName }

                    CowProfileUi(
                        name = cow.cowName,
                        breed = "PURE CROSSBREED",
                        records = cowEntries.map { entry ->
                            CowRecordUi(
                                date = entry.date.toDisplayDate(),
                                liters = "${entry.litreSupplied}L",
                                amount = "₹${"%.2f".format(entry.totalAmountReceived)}"
                            )
                        },
                        isExpanded = false
                    )
                }

                ProfileUiState(
                    userName = "Kiran Aish",
                    profileTitle = "PREMIUM DAIRY FARMER",
                    myCows = cows.size,
                    totalMilk = "%.1f".format(totalMilk),
                    totalMilkUnit = "Liters",
                    earnings = "₹%.2f".format(totalEarnings),
                    email = "kiranaish15@gmail.com",
                    phone = "+91 9900887766",
                    cows = cowCards
                )
            }.collect { updatedState ->
                _uiState.value = updatedState
            }
        }
    }

    fun toggleCow(index: Int) {
        val updated = _uiState.value.cows.toMutableList()
        if (index !in updated.indices) return

        val item = updated[index]
        updated[index] = item.copy(isExpanded = !item.isExpanded)

        _uiState.value = _uiState.value.copy(cows = updated)
    }

    fun deleteCow(name: String) {
        viewModelScope.launch {
            cowRepository.deleteCowByName(name)
        }
    }
    fun clearActivityRecords() {
        viewModelScope.launch {
            milkRepository.deleteAllMilkEntries()
            expenseRepository.deleteAllExpenseEntries()
            cowRepository.deleteAllCows()
        }
    }
    fun updateUserName(name: String) {
        viewModelScope.launch {
            val current = profile.value ?: return@launch
            userProfileRepository.upsertProfile(
                current.copy(userName = name.trim())
            )
        }
    }

    fun updateProfileImage(uri: String?) {
        viewModelScope.launch {
            val current = profile.value ?: return@launch
            userProfileRepository.upsertProfile(
                current.copy(profileImageUri = uri)
            )
        }
    }
}

private fun Long.toDisplayDate(): String {
    val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
    return sdf.format(Date(this))
}