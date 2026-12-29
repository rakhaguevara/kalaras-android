package com.example.smartcalendar.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** The only place the app reads the time; the engine always receives it as a parameter. */
interface Jam {
    val zona: ZoneId
    fun sekarang(): Instant
    fun hariIni(): LocalDate = sekarang().atZone(zona).toLocalDate()
}
