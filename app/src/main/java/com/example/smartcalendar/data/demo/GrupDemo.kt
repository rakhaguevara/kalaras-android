package com.example.smartcalendar.data.demo

import com.example.smartcalendar.data.Ajakan
import com.example.smartcalendar.data.Anggota
import com.example.smartcalendar.data.Grup
import com.example.smartcalendar.engine.Rentang
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Two example groups, the same for every persona, built from the Monday of the demo week. */
internal fun grupDemo(awal: LocalDate, zona: ZoneId): List<Grup> {
    /** "9-12" or "7.30-11" on day [hari]; 0 is Monday. */
    fun rentang(hari: Int, teks: String): Rentang {
        val (mulai, selesai) = teks.split("-").map { jam ->
            val (angka, menit) = (jam.split(".") + "0").map { it.toInt() }
            awal.plusDays(hari.toLong()).atTime(LocalTime.of(angka, menit)).atZone(zona).toInstant()
        }
        return Rentang(mulai, selesai)
    }

    /** One text per day from Monday, blocks separated by spaces. */
    fun pekan(vararg hari: String) = hari.flatMapIndexed { urutan, isi ->
        isi.split(" ").filter { it.isNotEmpty() }.map { rentang(urutan, it) }
    }

    val dinda = Anggota(
        "Dinda",
        "DN",
        pekan("9-12 15-17", "8-10 13-15", "7.30-11 15.30-17.30", "9-12 14-16", "7-11 13-14.30", "10-12", "8-10"),
    )
    return listOf(
        Grup(
            id = "g-seminar",
            nama = "Panitia Seminar",
            berbagi = true,
            anggota = listOf(
                dinda,
                Anggota(
                    "Alif",
                    "AL",
                    pekan("7-9 13-16", "10-12 16-18", "9-11.30 13-14 19-21", "7-9 15-17", "9-12", "8-11 16-18", ""),
                ),
                Anggota(
                    "Sari",
                    "SR",
                    pekan("8-11", "9-11 13-16", "8-10 16-18", "8-10.30 13-15 19-20.30", "13-15", "13-15", "16-19"),
                ),
                Anggota("Bima", "BM", sibuk = null),
            ),
            ajakan = listOf(
                Ajakan("j-dieng", "Trip Dieng", pengirim = "Dinda", waktu = rentang(5, "7-20"), bisa = 3),
                Ajakan(
                    "j-evaluasi",
                    "Rapat evaluasi panitia",
                    pengirim = null,
                    waktu = rentang(3, "16-17"),
                    bisa = 3,
                    bentrok = 2,
                    mencariWaktu = true,
                ),
            ),
        ),
        Grup(
            id = "g-uiux",
            nama = "Kelompok UI/UX",
            berbagi = true,
            anggota = listOf(
                Anggota("Nadia", "ND", pekan("10-12", "7-9", "10-12 14-16", "13-15", "13.30-15.30", "", "9-11")),
                dinda,
            ),
        ),
    )
}
