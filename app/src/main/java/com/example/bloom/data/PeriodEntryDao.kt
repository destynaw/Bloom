package com.example.bloom.data

import androidx.room.Dao
import androidx.room.Delete // Added import for @Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PeriodEntryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(periodEntry: PeriodEntry)

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC")
    fun getAllEntries(): Flow<List<PeriodEntry>>

    @Query("SELECT * FROM period_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): PeriodEntry? // Added/Corrected this function

    @Delete
    suspend fun delete(periodEntry: PeriodEntry) // Added this function, assuming it's needed by DummyPeriodEntryDao and is a common DAO operation

    // @Query("SELECT * FROM period_entries ORDER BY startDate DESC LIMIT 1")
    // fun getLatestEntry(): Flow<PeriodEntry?>
}
