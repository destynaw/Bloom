package com.example.bloom

import android.app.Application
import com.example.bloom.data.BloomDatabase

class BloomApplication : Application() {

    // Using by lazy so the database and DAO are only created when they're needed
    // rather than when the application starts
    val database: BloomDatabase by lazy { BloomDatabase.getDatabase(this) }

    // You could also expose the DAO directly if preferred:
    // val periodEntryDao by lazy { database.periodEntryDao() }
}
