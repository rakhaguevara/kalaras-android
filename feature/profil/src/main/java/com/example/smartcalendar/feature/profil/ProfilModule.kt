package com.example.smartcalendar.feature.profil

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val profilModule = module {
    viewModel { ProfilViewModel(get()) }
}
