package com.example.ibinandroid.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ibinandroid.data.model.Bin
import com.example.ibinandroid.data.model.WeightLog
import com.example.ibinandroid.data.repository.BinRepository
import com.example.ibinandroid.data.repository.FakeBinRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DashboardViewModel(
    repository: BinRepository = FakeBinRepository(),
) : ViewModel() {
    val bins: StateFlow<List<Bin>> = repository.getBins()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val logs: StateFlow<List<WeightLog>> = repository.observeLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
