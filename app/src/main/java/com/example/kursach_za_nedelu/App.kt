package com.example.kursach_za_nedelu

import android.app.Application
import com.example.kursach_za_nedelu.data.AppDatabase
import com.example.kursach_za_nedelu.data.DatabaseSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            DatabaseSeeder.seedIfEmpty(AppDatabase.get(this@App))
        }
    }
}