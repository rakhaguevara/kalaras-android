package com.example.smartcalendar.engine

enum class KategoriBeban { RINGAN, PADAT, OVERLOAD }

/** "Seberapa berat harimu?", 1 to 5. Not a clinical scale. */
enum class TingkatCheckin(val nilai: Int) {
    SANGAT_RINGAN(1),
    RINGAN(2),
    SEDANG(3),
    BERAT(4),
    SANGAT_BERAT(5),
    ;

    val berat: Boolean get() = this >= BERAT
}

data class Poin(val nilai: Int, val kategori: KategoriBeban)

fun kategori(skor: Int): KategoriBeban = when {
    skor >= EngineConfig.AMBANG_OVERLOAD -> KategoriBeban.OVERLOAD
    skor >= EngineConfig.AMBANG_PADAT -> KategoriBeban.PADAT
    else -> KategoriBeban.RINGAN
}

/** P_d = min(100, S_d + c_d). S_d itself is never changed; a missed check-in adds nothing. */
fun hitungPoin(skorHarian: Int, checkin: TingkatCheckin?): Poin {
    val tambahan = when (checkin) {
        TingkatCheckin.SEDANG -> EngineConfig.TAMBAHAN_LUMAYAN_PENUH
        TingkatCheckin.BERAT, TingkatCheckin.SANGAT_BERAT -> EngineConfig.TAMBAHAN_KEWALAHAN
        TingkatCheckin.SANGAT_RINGAN, TingkatCheckin.RINGAN, null -> 0
    }
    val nilai = minOf(100, skorHarian + tambahan)
    return Poin(nilai, kategori(nilai))
}

/** True when the most recent [EngineConfig.HARI_KEWALAHAN_BERTURUT] check-ins are all 4 or 5. */
fun perluSaranDukungan(riwayatTerbaruDulu: List<TingkatCheckin?>): Boolean {
    val jumlahHari = EngineConfig.HARI_KEWALAHAN_BERTURUT
    return riwayatTerbaruDulu.size >= jumlahHari &&
        riwayatTerbaruDulu.take(jumlahHari).all { it?.berat == true }
}
