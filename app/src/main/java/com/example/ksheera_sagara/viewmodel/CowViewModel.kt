package com.example.ksheera_sagara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ksheera_sagara.data.local.entity.CowEntity
import com.example.ksheera_sagara.data.repository.CowRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CowViewModel(
    private val repository: CowRepository
) : ViewModel() {

    val cows = repository.getAllCows()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    fun addCow(name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            repository.insertCow(
                CowEntity(
                    cowName = trimmed
                )
            )
        }
    }
}