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
import kotlinx.coroutines.flow.firstOrNull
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
        createDefaultProfileIfNeeded()
        observeProfile()
    }

    private fun createDefaultProfileIfNeeded() {
        viewModelScope.launch {
            if (userProfileRepository.observeProfile().firstOrNull() == null) {
                userProfileRepository.upsertProfile(
                    UserProfileEntity(
                        id = 1,
                        userName = "User",
                        email = "",
                        phone = "",
                        profileImageUri = null
                    )
                )
            }
        }
    }

    private fun observeProfile() {
        viewModelScope.launch {
            combine(
                cowRepository.getAllCows(),
                milkRepository.getAllMilkEntries(),
                userProfileRepository.observeProfile()
            ) { cows, milkEntries, profile ->
                val cowProfiles = cows.map { cow ->
                    val cowMilk = milkEntries.filter { it.cowName == cow.cowName }
                    CowProfileUi(
                        name = cow.cowName,
                        records = cowMilk.map {
                            CowRecordUi(
                                date = formatDate(it.date),
                                liters = "${it.litreSupplied}L",
                                amount = "₹${it.totalAmountReceived.toInt()}"
                            )
                        }
                    )
                }

                ProfileUiState(
                    userName = profile?.userName ?: "User",
                    email = profile?.email ?: "",
                    phone = profile?.phone ?: "",
                    profileImageUri = profile?.profileImageUri,
                    myCows = cows.size,
                    totalMilk = "%.1f".format(milkEntries.sumOf { it.litreSupplied }),
                    earnings = "₹${milkEntries.sumOf { it.totalAmountReceived }.toInt()}",
                    cows = cowProfiles
                )
            }.collect {
                _uiState.value = it
            }
        }
    }

    fun updateEmail(email: String) {
        viewModelScope.launch {
            val current = profile.value ?: UserProfileEntity(id = 1, userName = "User", email = "", phone = "")
            userProfileRepository.upsertProfile(current.copy(email = email.trim()))
        }
    }

    fun updatePhone(phone: String) {
        viewModelScope.launch {
            val current = profile.value ?: UserProfileEntity(id = 1, userName = "User", email = "", phone = "")
            userProfileRepository.upsertProfile(current.copy(phone = phone.trim()))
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
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch {
            val current = profile.value ?: UserProfileEntity(id = 1, userName = "User", email = "", phone = "")
            userProfileRepository.upsertProfile(current.copy(userName = name.trim()))
        }
    }

    fun updateProfileImage(uri: String?) {
        viewModelScope.launch {
            val current = profile.value ?: UserProfileEntity(id = 1, userName = "User", email = "", phone = "")
            userProfileRepository.upsertProfile(current.copy(profileImageUri = uri))
        }
    }

    private fun formatDate(millis: Long): String {
        return SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(millis))
    }
}
