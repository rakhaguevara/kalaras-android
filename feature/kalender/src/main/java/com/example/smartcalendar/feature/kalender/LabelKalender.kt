package com.example.smartcalendar.feature.kalender

import java.util.Locale

internal fun labelLokasi(lokasi: String): String {
    return when (lokasi.trim().lowercase(Locale.forLanguageTag("id-ID"))) {
        "sekre",
        "sekre himpunan",
        "sekretariat h mti",
        "sekretariat hmti" -> "Sekretariat HMTI"

        else -> lokasi
    }
}
