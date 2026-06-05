package com.example.ksheera_sagara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ksheera_sagara.data.repository.CowRepository
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import com.example.ksheera_sagara.data.repository.MilkRepository
import com.example.ksheera_sagara.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userProfileRepository: UserProfileRepository,
    private val cowRepository: CowRepository,
    private val milkRepository: MilkRepository,
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    val profile = userProfileRepository.observeProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun initProfile() {
        viewModelScope.launch {
            userProfileRepository.ensureDefaultProfile()
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch {
            userProfileRepository.updateUserName(name)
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