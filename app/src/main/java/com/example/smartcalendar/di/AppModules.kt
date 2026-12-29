package com.example.smartcalendar.di

import com.example.smartcalendar.data.di.dataModule
import com.example.smartcalendar.feature.beban.bebanModule
import com.example.smartcalendar.feature.kalender.kalenderModule
import com.example.smartcalendar.feature.profil.profilModule
import com.example.smartcalendar.feature.tambah.tambahModule
import com.example.smartcalendar.feature.tugas.tugasModule
import com.example.smartcalendar.kerangka.KerangkaViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

private val kerangkaModule = module {
    viewModel { KerangkaViewModel(get()) }
}

/** The one place where the implementations and the features are put together. */
val appModules = listOf(dataModule, kerangkaModule, kalenderModule, bebanModule, tambahModule, tugasModule, profilModule)
