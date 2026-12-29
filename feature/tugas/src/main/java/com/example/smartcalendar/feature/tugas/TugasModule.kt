package com.example.smartcalendar.feature.tugas

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val tugasModule = module {
    viewModel { TugasViewModel(get(), get()) }
    viewModel { BacaDokumenViewModel(get(), get(), get()) }
    viewModel { (tugasId: String) -> PecahViewModel(tugasId, get(), get(), get()) }
}
