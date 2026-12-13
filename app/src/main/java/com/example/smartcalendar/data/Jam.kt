package com.example.smartcalendar.data

import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.awalMinggu
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** The only place the app reads the time; the engine always receives it as a parameter. */
interface Jam {
    val zona: ZoneId
    fun sekarang(): Instant
    fun hariIni(): LocalDate = sekarang().atZone(zona).toLocalDate()
}

/**
 * Demo clock: frozen at Monday [JAM_DEMO] of the real current week, so every day of the demo week
 * is still in the future and alternative slots and work blocks can land anywhere in it.
 */
class JamDemo(
    override val zona: ZoneId = EngineConfig.ZONA_BAKU,
    sistem: Clock = Clock.systemUTC(),
) : Jam {
    val awalMinggu: LocalDate = awalMinggu(LocalDate.now(sistem.withZone(zona)))
    private val beku: Instant = awalMinggu.atTime(JAM_DEMO).atZone(zona).toInstant()

    override fun sekarang(): Instant = beku

    companion object {
        val JAM_DEMO: LocalTime = LocalTime.of(7, 0)
    }
}
