package com.example.crossychicken

import android.app.Application
import com.example.crossychicken.data.AppContainer
import com.example.crossychicken.data.DefaultAppContainer

class CrossyChickenApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
