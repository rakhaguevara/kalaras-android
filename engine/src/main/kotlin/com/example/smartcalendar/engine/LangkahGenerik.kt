package com.example.smartcalendar.engine

/**
 * Fallback breakdown when breakdown-activity fails (PTD-Mobile 8.7): generic steps with default
 * durations (asumsi) that the user can edit before scheduling.
 */
fun langkahGenerik(): List<Langkah> = listOf(
    Langkah("generik-1", 1, "Riset dan kerangka", 2.0),
    Langkah("generik-2", 2, "Draf pertama", 4.0),
    Langkah("generik-3", 3, "Revisi", 2.0),
    Langkah("generik-4", 4, "Finalisasi dan kirim", 1.0),
)
