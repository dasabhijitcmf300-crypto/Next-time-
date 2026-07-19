package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val repository = AppRepository(application)

    val wallet = repository.walletFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val selectedApps = repository.selectedAppsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val rewardHistory = repository.rewardHistoryFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun toggleApp(packageName: String, appName: String, isSelected: Boolean) {
        viewModelScope.launch {
            repository.toggleAppSelection(packageName, appName, isSelected)
        }
    }

    fun completeReward(packageName: String, appName: String) {
        viewModelScope.launch {
            repository.recordReward(5, packageName, appName)
        }
    }
}
