package com.example.smartcalendar.engine

enum class KategoriBeban { RINGAN, PADAT, OVERLOAD }

enum class TingkatCheckin { LEGA, LUMAYAN_PENUH, KEWALAHAN }

data class Poin(val nilai: Int, val kategori: KategoriBeban)

fun kategori(skor: Int): KategoriBeban = when {
    skor >= EngineConfig.AMBANG_OVERLOAD -> KategoriBeban.OVERLOAD
    skor >= EngineConfig.AMBANG_PADAT -> KategoriBeban.PADAT
    else -> KategoriBeban.RINGAN
}

/** P_d = min(100, S_d + c_d). S_d itself is never changed; a missed check-in adds nothing. */
fun hitungPoin(skorHarian: Int, checkin: TingkatCheckin?): Poin {
    val tambahan = when (checkin) {
        TingkatCheckin.LUMAYAN_PENUH -> EngineConfig.TAMBAHAN_LUMAYAN_PENUH
        TingkatCheckin.KEWALAHAN -> EngineConfig.TAMBAHAN_KEWALAHAN
        TingkatCheckin.LEGA, null -> 0
    }
    val nilai = minOf(100, skorHarian + tambahan)
    return Poin(nilai, kategori(nilai))
}

/** True when the most recent [EngineConfig.HARI_KEWALAHAN_BERTURUT] check-ins are all "kewalahan". */
fun perluSaranDukungan(riwayatTerbaruDulu: List<TingkatCheckin?>): Boolean {
    val jumlahHari = EngineConfig.HARI_KEWALAHAN_BERTURUT
    return riwayatTerbaruDulu.size >= jumlahHari &&
        riwayatTerbaruDulu.take(jumlahHari).all { it == TingkatCheckin.KEWALAHAN }
}
