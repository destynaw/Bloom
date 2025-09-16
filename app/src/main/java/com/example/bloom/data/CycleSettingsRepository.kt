package com.example.bloom.data

import android.content.Context
import android.content.SharedPreferences

class CycleSettingsRepository(context: Context) {

    private val prefsName = "BloomCycleSettingsPrefs"
    private val keyAverageCycleLength = "average_cycle_length"
    private val keyAveragePeriodLength = "average_period_length"

    private val preferences: SharedPreferences = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    // Default values if no settings are saved yet
    object Defaults {
        const val AVERAGE_CYCLE_LENGTH = 28 // Default to 28 days
        const val AVERAGE_PERIOD_LENGTH = 5   // Default to 5 days
    }

    fun saveSettings(averageCycleLength: Int, averagePeriodLength: Int) {
        with(preferences.edit()) {
            putInt(keyAverageCycleLength, averageCycleLength)
            putInt(keyAveragePeriodLength, averagePeriodLength)
            apply()
        }
    }

    fun getAverageCycleLength(): Int {
        return preferences.getInt(keyAverageCycleLength, Defaults.AVERAGE_CYCLE_LENGTH)
    }

    fun getAveragePeriodLength(): Int {
        return preferences.getInt(keyAveragePeriodLength, Defaults.AVERAGE_PERIOD_LENGTH)
    }

    // Optional: A combined function to get both settings if needed
    // fun getCycleSettings(): Pair<Int, Int> {
    //     return Pair(getAverageCycleLength(), getAveragePeriodLength())
    // }
}
