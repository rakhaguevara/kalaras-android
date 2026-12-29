package com.example.smartcalendar.data.ai

import com.example.smartcalendar.domain.ai.DrafEkstraksi
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.StatusAcara

/** A draft acara once every required field is filled. */
fun DrafEkstraksi.keAcara(id: String): Acara? {
    val m = mulai ?: return null
    val s = selesai ?: return null
    if (!s.isAfter(m)) return null
    return Acara(id, judul ?: return null, kategori ?: return null, m, s, lokasi, StatusAcara.DRAF, aturanUlang)
}
