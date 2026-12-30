package com.needora.app.di

import android.content.Context
import com.needora.app.data.auth.AuthRepository
import com.needora.app.data.preferences.UserPreferencesRepository

class AppContainer(context: Context) {
    private val appContext: Context = context.applicationContext

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(appContext)
    }
}
