package com.example.smartcalendar.di

import com.example.smartcalendar.data.AkunFirebase
import com.example.smartcalendar.data.AkunRepository
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.JamDemo
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.PreferensiDataStore
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.data.RepositoriDemo
import com.example.smartcalendar.data.ai.LayananAi
import com.example.smartcalendar.data.ai.LayananAiDemo
import com.example.smartcalendar.data.demo.AiTersimpan
import com.example.smartcalendar.ui.KerangkaViewModel
import com.example.smartcalendar.ui.beban.BebanViewModel
import com.example.smartcalendar.ui.beranda.BerandaViewModel
import com.example.smartcalendar.ui.grup.GrupViewModel
import com.example.smartcalendar.ui.kalender.KalenderViewModel
import com.example.smartcalendar.ui.masuk.MasukViewModel
import com.example.smartcalendar.ui.profil.ProfilViewModel
import com.example.smartcalendar.ui.tambah.TabInput
import com.example.smartcalendar.ui.tambah.TambahViewModel
import com.example.smartcalendar.ui.tugas.BacaDokumenViewModel
import com.example.smartcalendar.ui.tugas.PecahViewModel
import com.example.smartcalendar.ui.tugas.TugasViewModel
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalDate
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

/** Demo bindings. The Supabase implementations replace these without touching any screen. */
private val dataModule = module {
    single { JamDemo() } bind Jam::class
    single { RepositoriDemo(get()) } bind KalenderRepository::class
    single<PreferensiRepository> { PreferensiDataStore(androidContext()) }
    single<AkunRepository> { AkunFirebase(FirebaseAuth.getInstance().apply { setLanguageCode("id") }) }
    single<LayananAi> {
        val jam = get<JamDemo>()
        val tersimpan = AiTersimpan(jam.awalMinggu, jam.zona)
        LayananAiDemo { tersimpan }
    }
}

private val viewModelModule = module {
    viewModel { KerangkaViewModel(get(), get()) }
    viewModel { BerandaViewModel(get(), get(), get()) }
    viewModel { (tanggal: LocalDate) -> KalenderViewModel(get(), get(), tanggal) }
    viewModel { BebanViewModel(get(), get(), get()) }
    viewModel { (tab: TabInput) -> TambahViewModel(get(), get(), get(), tab) }
    viewModel { TugasViewModel(get(), get()) }
    viewModel { BacaDokumenViewModel(get(), get(), get()) }
    viewModel { (tugasId: String) -> PecahViewModel(tugasId, get(), get(), get()) }
    viewModel { GrupViewModel(get(), get()) }
    viewModel { ProfilViewModel(get(), get(), get(), get()) }
    viewModel { MasukViewModel(get(), get()) }
}

val appModules = listOf(dataModule, viewModelModule)
