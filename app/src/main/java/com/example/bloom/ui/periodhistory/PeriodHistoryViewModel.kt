package com.example.bloom.ui.periodhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bloom.data.PeriodEntry
import com.example.bloom.data.PeriodEntryDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class PeriodHistoryViewModel(periodEntryDao: PeriodEntryDao) : ViewModel() {

    val allEntries: StateFlow<List<PeriodEntry>> = periodEntryDao.getAllEntries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000), // Keep active for 5s after last subscriber
            initialValue = emptyList()
        )
}
