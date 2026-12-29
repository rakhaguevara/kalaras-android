package com.example.smartcalendar.data.demo

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Stored Edge Function responses for demo mode (PTD-Mobile 10). They are raw JSON on purpose: the
 * demo goes through the same parsing and client validation as a live response would.
 * Dates are relative to the Monday of the demo week ([awal]).
 */
class AiTersimpan(private val awal: LocalDate, private val zona: ZoneId) {

    private fun waktu(hari: Int, jam: String): String =
        awal.plusDays(hari.toLong()).atTime(LocalTime.parse(jam)).atZone(zona)
            .toOffsetDateTime().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

    private fun tanggal(hari: Int): String = awal.plusDays(hari.toLong()).toString()

    /** extract-event, keyed by the normalized sentence. */
    fun ekstrakAcara(kalimat: String): String? = when (normal(kalimat)) {
        normal(DataDemo.KALIMAT_UKM) -> """
            {"acara":[{"judul":"Rapat UKM","kategori":"organisasi",
              "mulai":"${waktu(1, "19:00")}","selesai":"${waktu(1, "21:00")}",
              "aturan_ulang":"FREQ=WEEKLY;BYDAY=TU,TH","lokasi":null,"keyakinan":0.86,
              "catatan":"Lokasi tidak disebut."}],
             "perlu_konfirmasi":["lokasi"]}
        """

        normal(DataDemo.KALIMAT_FUTSAL) -> """
            {"acara":[{"judul":"Latihan futsal","kategori":"pribadi",
              "mulai":"${waktu(4, "16:00")}","selesai":"${waktu(4, "18:00")}",
              "aturan_ulang":null,"lokasi":null,"keyakinan":0.9}],
             "perlu_konfirmasi":[]}
        """

        normal(DataDemo.KALIMAT_SHIFT) -> """
            {"acara":[{"judul":"Shift tambahan kafe","kategori":"kerja",
              "mulai":"${waktu(1, "16:00")}","selesai":"${waktu(1, "22:00")}",
              "aturan_ulang":"FREQ=WEEKLY;BYDAY=TU,WE","lokasi":"Kafe dekat kampus","keyakinan":0.88}],
             "perlu_konfirmasi":[]}
        """

        normal(DataDemo.KALIMAT_KELOMPOK) -> """
            {"acara":[{"judul":"Kerja kelompok","kategori":"kuliah",
              "mulai":"${waktu(3, "19:00")}","selesai":"${waktu(3, "20:00")}",
              "aturan_ulang":null,"lokasi":null,"keyakinan":0.82,
              "catatan":"Kategori ditebak dari kata kerja kelompok."}],
             "perlu_konfirmasi":["kategori"]}
        """

        normal(DataDemo.KALIMAT_FOTOGRAFI) -> """
            {"acara":[{"judul":"Kumpul UKM fotografi","kategori":"organisasi",
              "mulai":"${waktu(5, "09:00")}","selesai":"${waktu(5, "11:00")}",
              "aturan_ulang":null,"lokasi":null,"keyakinan":0.91}],
             "perlu_konfirmasi":[]}
        """

        normal(DataDemo.KALIMAT_MENTORING) -> """
            {"acara":[{"judul":"Mentoring angkatan","kategori":"organisasi",
              "mulai":"${waktu(2, "16:00")}","selesai":"${waktu(2, "18:00")}",
              "aturan_ulang":null,"lokasi":null,"keyakinan":0.89}],
             "perlu_konfirmasi":[]}
        """

        else -> null
    }

    /** breakdown-activity, matched by a keyword in the activity title. Unknown titles use the fallback steps. */
    fun pecahKegiatan(judul: String): String? {
        val judulKecil = judul.lowercase()
        return when {
            "esai" in judulKecil ->
                """
                {"langkah":[
                  {"urutan":1,"judul":"Baca referensi dan catat poin","estimasi_jam_min":1.5,"estimasi_jam_maks":2.5},
                  {"urutan":2,"judul":"Susun kerangka esai","estimasi_jam_min":1.0,"estimasi_jam_maks":1.5},
                  {"urutan":3,"judul":"Tulis draf pertama","estimasi_jam_min":2.0,"estimasi_jam_maks":3.0},
                  {"urutan":4,"judul":"Revisi dan rapikan sitasi","estimasi_jam_min":1.0,"estimasi_jam_maks":1.5}],
                 "catatan":"Estimasi untuk esai sekitar 1.500 kata."}
            """

            "karya" in judulKecil ->
                """
                {"langkah":[
                  {"urutan":1,"judul":"Pahami brief dan kriteria penilaian","estimasi_jam_min":1.0,"estimasi_jam_maks":1.5},
                  {"urutan":2,"judul":"Riset masalah dan referensi","estimasi_jam_min":2.0,"estimasi_jam_maks":3.0},
                  {"urutan":3,"judul":"Rancang konsep solusi","estimasi_jam_min":2.0,"estimasi_jam_maks":3.0},
                  {"urutan":4,"judul":"Kerjakan karya","estimasi_jam_min":3.0,"estimasi_jam_maks":5.0},
                  {"urutan":5,"judul":"Finalisasi dan unggah berkas","estimasi_jam_min":1.0,"estimasi_jam_maks":1.5}],
                 "catatan":null}
            """

            "laporan keuangan" in judulKecil ->
                """
                {"langkah":[
                  {"urutan":1,"judul":"Rekap transaksi bulan ini","estimasi_jam_min":1.0,"estimasi_jam_maks":1.5},
                  {"urutan":2,"judul":"Susun laporan dan grafik","estimasi_jam_min":1.5,"estimasi_jam_maks":2.0},
                  {"urutan":3,"judul":"Cek ulang dan kirim ke klien","estimasi_jam_min":0.5,"estimasi_jam_maks":1.0}]}
            """

            "laporan praktikum" in judulKecil ->
                """
                {"langkah":[
                  {"urutan":1,"judul":"Rapikan hasil percobaan","estimasi_jam_min":0.75,"estimasi_jam_maks":1.0},
                  {"urutan":2,"judul":"Tulis pembahasan","estimasi_jam_min":1.0,"estimasi_jam_maks":1.5},
                  {"urutan":3,"judul":"Kesimpulan dan format","estimasi_jam_min":0.5,"estimasi_jam_maks":0.75}]}
            """

            else -> null
        }
    }

    /** read-document for the sample poster. One item has a reversed range and is dropped by validation. */
    fun bacaPosterContoh(): String = """
        {"acara":{"nama":"Kompetisi Inovasi Kampus Hijau","penyelenggara":"BEM Fakultas (contoh)"},
         "tanggal_penting":[
           {"jenis":"pendaftaran","judul":"Pendaftaran tim","mulai":"${tanggal(1)}","selesai":"${tanggal(9)}",
            "jam":null,"keyakinan":0.93,"sumber":"Poster, blok tanggal di tengah"},
           {"jenis":"technical_meeting","judul":"Technical meeting","mulai":"${tanggal(10)}","selesai":null,
            "jam":"19.00","keyakinan":0.81,"sumber":"Poster, baris bawah"},
           {"jenis":"pengumpulan","judul":"Pengumpulan karya","mulai":"${tanggal(13)}","selesai":null,
            "jam":"23.59","keyakinan":0.9,"sumber":"Poster, blok tanggal di tengah"},
           {"jenis":"pengumuman","judul":"Pengumuman finalis","mulai":null,"selesai":null,
            "jam":null,"keyakinan":0.55,"sumber":"Poster, pojok kanan bawah"},
           {"jenis":"final","judul":"Final dan presentasi","mulai":"${tanggal(27)}","selesai":null,
            "jam":"08.00","keyakinan":0.74,"sumber":"Poster, baris bawah"},
           {"jenis":"lainnya","judul":"Webinar persiapan","mulai":"${tanggal(6)}","selesai":"${tanggal(4)}",
            "jam":null,"keyakinan":0.4,"sumber":"Poster, pita atas"}],
         "perlu_konfirmasi":["Tahun pengumuman finalis tidak tertulis di poster."]}
    """

    private fun normal(teks: String) = teks.trim().lowercase().replace(Regex("\\s+"), " ").trimEnd('.')
}
