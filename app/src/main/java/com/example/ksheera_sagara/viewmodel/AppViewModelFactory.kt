package com.example.ksheera_sagara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ksheera_sagara.data.repository.CowRepository
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import com.example.ksheera_sagara.data.repository.MilkRepository
import com.example.ksheera_sagara.data.repository.UserProfileRepository
import com.example.ksheera_sagara.ui.home.HomeViewModel
import com.example.ksheera_sagara.ui.profile.ProfileViewModel
import com.example.ksheera_sagara.ui.settings.SettingsViewModel

class AppViewModelFactory(
    private val milkRepository: MilkRepository,
    private val expenseRepository: ExpenseRepository,
    private val cowRepository: CowRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MilkViewModel::class.java) -> {
                MilkViewModel(milkRepository) as T
            }

            modelClass.isAssignableFrom(ExpenseViewModel::class.java) -> {
                ExpenseViewModel(expenseRepository) as T
            }

            modelClass.isAssignableFrom(CowViewModel::class.java) -> {
                CowViewModel(cowRepository) as T
            }

            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(
                    milkRepository,
                    expenseRepository,
                    userProfileRepository
                ) as T
            }

            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(
                    cowRepository,
                    milkRepository,
                    expenseRepository,
                    userProfileRepository
                ) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(userProfileRepository) as T
            }

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}