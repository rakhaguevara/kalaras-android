package com.example.smartcalendar

import android.app.Application
import android.util.Log
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.di.appModules
import com.example.smartcalendar.mvvm.LogMvvm
import com.example.smartcalendar.pengingat.aturJadwalPengingat
import com.example.smartcalendar.widget.perbaruiSemuaWidget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class KalarasApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) LogMvvm.tulis = { Log.d(LogMvvm.TAG, it) }
        val koin = startKoin {
            androidContext(this@KalarasApp)
            modules(appModules)
        }.koin
        ikutiPerubahan(koin.get(), koin.get())
    }

    /** Keeps the background reminder and the home screen widget in step with the app. */
    private fun ikutiPerubahan(preferensi: PreferensiRepository, repo: KalenderRepository) {
        val lingkup = MainScope()
        lingkup.launch {
            preferensi.sesi
                .map { it.sudahMasuk && it.pengingatAktif }
                .distinctUntilChanged()
                .collect { aturJadwalPengingat(this@KalarasApp, it) }
        }
        lingkup.launch {
            combine(preferensi.sesi, repo.keadaan) { sesi, keadaan -> sesi to keadaan.kalender }
                .distinctUntilChanged()
                .collect { perbaruiSemuaWidget(this@KalarasApp) }
        }
    }
}
