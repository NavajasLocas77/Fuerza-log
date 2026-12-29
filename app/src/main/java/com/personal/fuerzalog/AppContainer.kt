package com.personal.fuerzalog

import android.content.Context
import com.personal.fuerzalog.data.local.AppDatabase
import com.personal.fuerzalog.data.local.preferences.UserPreferences
import com.personal.fuerzalog.data.repository.GymRepository

/**
 * Inyección de dependencias manual ultraligera (sin Hilt/Dagger para minimizar tamaño de APK y arranque).
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext)
    }

    val preferences: UserPreferences by lazy {
        UserPreferences(appContext)
    }

    val repository: GymRepository by lazy {
        GymRepository(
            database = database,
            preferences = preferences
        )
    }
}
