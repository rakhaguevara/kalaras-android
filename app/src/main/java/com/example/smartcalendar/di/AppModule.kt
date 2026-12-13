package com.example.smartcalendar.di

import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.JamDemo
import com.example.smartcalendar.data.RepositoriKalaras
import com.example.smartcalendar.data.ai.LayananAi
import com.example.smartcalendar.data.ai.LayananAiDemo
import com.example.smartcalendar.data.demo.AiTersimpan
import com.example.smartcalendar.ui.beban.BebanViewModel
import com.example.smartcalendar.ui.kalender.KalenderViewModel
import com.example.smartcalendar.ui.profil.ProfilViewModel
import com.example.smartcalendar.ui.tambah.TambahViewModel
import com.example.smartcalendar.ui.tugas.BacaDokumenViewModel
import com.example.smartcalendar.ui.tugas.PecahViewModel
import com.example.smartcalendar.ui.tugas.TugasViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

// Demo mode only for now. The Supabase client and live repositories replace the demo bindings later.
val appModule = module {
    single { JamDemo() } bind Jam::class
    single { RepositoriKalaras(get()) }
    single<LayananAi> {
        val jam = get<JamDemo>()
        val tersimpan = AiTersimpan(jam.awalMinggu, jam.zona)
        LayananAiDemo { tersimpan }
    }

    viewModel { KalenderViewModel(get(), get()) }
    viewModel { BebanViewModel(get(), get()) }
    viewModel { TugasViewModel(get(), get()) }
    viewModel { ProfilViewModel(get()) }
    viewModel { BacaDokumenViewModel(get(), get(), get()) }
    viewModel { (drafId: String) -> TambahViewModel(drafId.ifEmpty { null }, get(), get(), get()) }
    viewModel { (tugasId: String) -> PecahViewModel(tugasId, get(), get(), get()) }
}
