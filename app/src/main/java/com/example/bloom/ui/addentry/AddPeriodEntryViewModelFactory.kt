package com.example.bloom.ui.addentry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bloom.data.PeriodEntryDao

class AddPeriodEntryViewModelFactory(private val periodEntryDao: PeriodEntryDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddPeriodEntryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddPeriodEntryViewModel(periodEntryDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
