package com.example.smartcalendar

import android.app.Application
import com.example.smartcalendar.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class KalarasApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@KalarasApp)
            modules(appModule)
        }
    }
}
