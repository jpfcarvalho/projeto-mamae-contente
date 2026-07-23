package com.projeto.mamaecontente

import android.app.Application
import com.projeto.mamaecontente.auth.AuthManager
import com.projeto.mamaecontente.auth.AuthService
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AuthManager.init(this)
        AuthService.init(this)
    }
}
