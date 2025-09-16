package com.example.bloom.ui.periodhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bloom.data.PeriodEntryDao

class PeriodHistoryViewModelFactory(private val periodEntryDao: PeriodEntryDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PeriodHistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PeriodHistoryViewModel(periodEntryDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
