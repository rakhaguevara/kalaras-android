package com.example.smartcalendar.feature.beban

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val bebanModule = module {
    viewModel { BebanViewModel(get(), get()) }
}
