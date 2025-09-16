package com.example.bloom.ui.addentry

import androidx.lifecycle.ViewModel
import com.example.bloom.data.PeriodEntry
import com.example.bloom.data.PeriodEntryDao
import java.time.LocalDate // Ditambahkan import LocalDate
import java.time.ZoneOffset // Ditambahkan import ZoneOffset

class AddPeriodEntryViewModel(private val periodEntryDao: PeriodEntryDao) : ViewModel() {

    // dateFormat dan parseDateToLong tidak lagi diperlukan

    suspend fun saveEntry(
        startDate: LocalDate, 
        endDate: LocalDate, 
        symptoms: String?, 
        notes: String?
    ): Boolean {
        return try {
            // Konversi LocalDate ke Long (epoch milliseconds di UTC midnight)
            val startDateLong = startDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val endDateLong = endDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

            val entry = PeriodEntry(
                startDate = startDateLong,
                endDate = endDateLong, // Tambahkan endDate ke PeriodEntry
                symptoms = symptoms?.takeIf { it.isNotBlank() },
                notes = notes?.takeIf { it.isNotBlank() }
            )
            periodEntryDao.insert(entry)
            true // Indicate success
        } catch (e: Exception) {
            println("Error saving entry: ${e.message}")
            false // Indicate failure (database or other exception)
        }
    }
}
