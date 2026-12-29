package com.example.smartcalendar

import android.app.Application
import android.util.Log
import com.example.smartcalendar.di.appModules
import com.example.smartcalendar.mvvm.LogMvvm
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class KalarasApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) LogMvvm.tulis = { Log.d(LogMvvm.TAG, it) }
        startKoin {
            androidContext(this@KalarasApp)
            modules(appModules)
        }
    }
}
