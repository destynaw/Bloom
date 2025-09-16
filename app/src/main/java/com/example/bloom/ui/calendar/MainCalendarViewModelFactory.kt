package com.example.bloom.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bloom.data.PeriodEntryDao

class MainCalendarViewModelFactory(private val periodEntryDao: PeriodEntryDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainCalendarViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainCalendarViewModel(periodEntryDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
