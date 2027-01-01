package com.example.smartcalendar.ui.beranda

import com.example.smartcalendar.engine.KeadaanPet
import com.example.smartcalendar.engine.SaranRingankan
import com.example.smartcalendar.engine.TingkatPeringatan
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.engine.namaHari
import com.example.smartcalendar.ui.komponen.hariJamTeks
import com.example.smartcalendar.ui.komponen.rentangJam
import java.time.ZoneId

/** Every sentence here is a template filled with engine numbers; no AI text. */

/** How full the chosen day is, then the one thing worth knowing about it. */
internal fun kalimatHari(ui: BerandaUiState): String {
    val jam = "${angkaJam(ui.ringkas.jamTerisi)} dari ${angkaJam(ui.kapasitasJam)} jam terisi."
    val lewat = ui.ringkas.jamTerisi - ui.kapasitasJam
    val kosong = ui.ringkas.kosong
    return when {
        lewat > 0 -> "$jam Lewat ${angkaJam(lewat)} jam."
        kosong != null -> "$jam Kosong paling lama ${rentangJam(kosong.mulai, kosong.selesai, ui.zona)}."
        else -> jam
    }
}

/** Why the pet looks the way it does. [sebutan] is the day, such as "Besok" or "Rabu". */
internal fun alasanPet(pet: KeadaanPet, sebutan: String): String {
    if (!pet.adaJadwal) return "Isi jadwalmu dulu, nanti aku ikut menyesuaikan."
    val jam = "$sebutan terisi ${angkaJam(pet.jamTerisi)} dari ${angkaJam(pet.kapasitasJam)} jam."
    val tidur = pet.tidurKurang ?: return jam
    return "$jam Jarak ke kegiatan pagi berikutnya ${angkaJam(tidur.jarak.toMinutes() / 60.0)} jam, " +
        "kurang dari ${angkaJam(tidur.minimum.toMinutes() / 60.0)} jam."
}

internal fun BerandaUiState.alasanPet(): String =
    alasanPet(pet, if (dipilih == hariIni) "Hari ini" else namaHari(dipilih))

/** The reply right after the check-in; the load of tomorrow comes first. */
internal fun balasanTeks(pet: KeadaanPet, peringatan: TingkatPeringatan): String {
    val besok = alasanPet(pet, "Besok")
    return when (peringatan) {
        TingkatPeringatan.TIDAK_ADA -> besok

        TingkatPeringatan.CATATAN -> "$besok Tiga jawaban terakhirmu lebih berat dari biasanya."

        TingkatPeringatan.PERINGATAN -> "$besok Itu melewati batasmu."

        TingkatPeringatan.PERINGATAN_KUAT ->
            "$besok Itu melewati batasmu, dan tiga jawaban terakhirmu lebih berat dari biasanya."
    }
}

internal fun saranTeks(saran: SaranRingankan, zona: ZoneId): String =
    "Pindahkan ${saran.acara.judul} ke ${saran.mulai.hariJamTeks(zona)}? " +
        "Besok jadi ${angkaJam(saran.jamSesudah)} jam."
