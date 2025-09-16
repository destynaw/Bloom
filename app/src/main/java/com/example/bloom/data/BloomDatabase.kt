package com.example.bloom.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PeriodEntry::class], version = 1, exportSchema = false)
abstract class BloomDatabase : RoomDatabase() {

    abstract fun periodEntryDao(): PeriodEntryDao

    companion object {
        @Volatile
        private var INSTANCE: BloomDatabase? = null

        fun getDatabase(context: Context): BloomDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BloomDatabase::class.java,
                    "bloom_database"
                )
                .fallbackToDestructiveMigration() // Not recommended for production
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
