package com.example.smartcalendar.data.di

import com.example.smartcalendar.data.JamDemo
import com.example.smartcalendar.data.RepositoriDemo
import com.example.smartcalendar.data.ai.LayananAiDemo
import com.example.smartcalendar.data.demo.AiTersimpan
import com.example.smartcalendar.domain.Jam
import com.example.smartcalendar.domain.KalenderRepository
import com.example.smartcalendar.domain.ai.LayananAi
import org.koin.dsl.bind
import org.koin.dsl.module

/** Demo bindings. The Supabase implementations replace these without touching any feature. */
val dataModule = module {
    single { JamDemo() } bind Jam::class
    single { RepositoriDemo(get()) } bind KalenderRepository::class
    single<LayananAi> {
        val jam = get<JamDemo>()
        val tersimpan = AiTersimpan(jam.awalMinggu, jam.zona)
        LayananAiDemo { tersimpan }
    }
}
