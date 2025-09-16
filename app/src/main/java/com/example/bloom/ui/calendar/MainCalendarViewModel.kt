package com.example.bloom.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bloom.data.PeriodEntry
import com.example.bloom.data.PeriodEntryDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MainCalendarViewModel(periodEntryDao: PeriodEntryDao) : ViewModel() {

    // Mengambil semua entri periode sebagai StateFlow agar bisa diobservasi oleh UI
    val loggedPeriods: StateFlow<List<PeriodEntry>> = periodEntryDao.getAllEntries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L), // Berhenti berlangganan setelah 5 detik tidak aktif
            initialValue = emptyList() // Nilai awal sebelum data dari database diterima
        )
}
