package com.example.smartcalendar.feature.kalender

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val kalenderModule = module {
    viewModel { KalenderViewModel(get(), get()) }
}
