package com.example.smartcalendar.feature.tambah

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val tambahModule = module {
    viewModel { TambahViewModel(get(), get(), get()) }
}
