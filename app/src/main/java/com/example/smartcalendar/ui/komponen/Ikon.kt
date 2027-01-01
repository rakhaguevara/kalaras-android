package com.example.smartcalendar.ui.komponen

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Line icons from Lucide 1.98.0 (ISC, see assets/lisensi.txt); the string is the Lucide name.
 * Color comes from Icon's tint, so the stroke color here does not matter.
 */
object Ikon {
    val Tambah = ikon("plus", "M5 12h14", "M12 5v14")
    val Kurang = ikon("minus", "M5 12h14")
    val Tutup = ikon("x", "M18 6 6 18", "m6 6 12 12")
    val Kiri = ikon("chevron-left", "m15 18-6-6 6-6")
    val Kanan = ikon("chevron-right", "m9 18 6-6-6-6")
    val PanahKanan = ikon("arrow-right", "M5 12h14", "m12 5 7 7-7 7")
    val Bawah = ikon("chevron-down", "m6 9 6 6 6-6")
    val Centang = ikon("check", "M20 6 9 17l-5-5")
    val Kalender = ikon(
        "calendar-days",
        "M8 2v3",
        "M16 2v3",
        "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2z",
        "M3 9h18",
        "M8 13h.01",
        "M12 13h.01",
        "M16 13h.01",
        "M8 17h.01",
        "M12 17h.01",
        "M16 17h.01",
    )
    val Beranda = ikon(
        "house",
        "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8",
        "M3 10a2 2 0 0 1 .709-1.528l7-6a2 2 0 0 1 2.582 0l7 6A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 " +
            "0 1-2-2z",
    )
    val Beban = ikon(
        "activity",
        "M22 12h-2.48a2 2 0 0 0-1.93 1.46l-2.35 8.36a.25.25 0 0 1-.48 0L9.24 2.18a.25.25 0 0 0-.48 " +
            "0l-2.35 8.36A2 2 0 0 1 4.49 12H2",
    )
    val Tugas = ikon("list-checks", "M13 5h8", "M13 12h8", "M13 19h8", "m3 17 2 2 4-4", "m3 7 2 2 4-4")
    val Grup = ikon(
        "users-round",
        "M14 21a6 6 0 0 0-12 0",
        "M22 17a6 6 0 0 0-6-6 4 4 0 1 0-3.2-6.4",
        "M4 11a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z",
    )
    val Profil = ikon("user", "M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2", "M8 7a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z")

    /** Safe status. */
    val Aman = ikon("circle-check", "M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "m16 9-5.5 5.5L8 12")

    /** Caution status. */
    val Segitiga = ikon(
        "triangle-alert",
        "m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3",
        "M12 9v4",
        "M12 17h.01",
    )

    /** Alert status. */
    val Seru = ikon("circle-alert", "M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "M12 8L12 12", "M12 16L12.01 16")
    val Jam = ikon("clock", "M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "M12 6v6l4 2")
    val Lokasi = ikon(
        "map-pin",
        "M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 " +
            "0 1 16 0",
        "M9 10a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z",
    )
    val Hapus = ikon(
        "trash-2",
        "M10 11v6",
        "M14 11v6",
        "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6",
        "M3 6h18",
        "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2",
    )

    /** AI marker, used only next to AI content. */
    val Kilau = ikon(
        "sparkle",
        "M11.017 2.814a1 1 0 0 1 1.966 0l1.051 5.558a2 2 0 0 0 1.594 1.594l5.558 1.051a1 1 0 0 1 0 " +
            "1.966l-5.558 1.051a2 2 0 0 0-1.594 1.594l-1.051 5.558a1 1 0 0 1-1.966 0l-1.051-5.558a2 2 0 0 " +
            "0-1.594-1.594l-5.558-1.051a1 1 0 0 1 0-1.966l5.558-1.051a2 2 0 0 0 1.594-1.594z",
    )
    val Dokumen = ikon(
        "file-text",
        "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 " +
            "8v12a2 2 0 0 1-2 2z",
        "M14 2v5a1 1 0 0 0 1 1h5",
        "M10 9H8",
        "M16 13H8",
        "M16 17H8",
    )
    val Undangan = ikon(
        "message-square-text",
        "M22 17a2 2 0 0 1-2 2H6.828a2 2 0 0 0-1.414.586l-2.202 2.202A.71.71 0 0 1 2 21.286V5a2 2 0 0 " +
            "1 2-2h16a2 2 0 0 1 2 2z",
        "M7 11h10",
        "M7 15h6",
        "M7 7h8",
    )
    val Poster = ikon(
        "image-plus",
        "M16 5h6",
        "M19 2v6",
        "M21 11.5V19a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h7.5",
        "m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21",
        "M7 9a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z",
    )
    val TugasBaru = ikon(
        "square-pen",
        "M12 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7",
        "M18.375 2.625a1 1 0 0 1 3 3l-9.013 9.014a2 2 0 0 1-.853.505l-2.873.84a.5.5 0 0 " +
            "1-.62-.62l.84-2.873a2 2 0 0 1 .506-.852z",
    )
    val Ubah = ikon(
        "pencil",
        "M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 " +
            ".623.622l4.353-1.32a2 2 0 0 0 .83-.497z",
        "m15 5 4 4",
    )
    val CariWaktu = ikon(
        "calendar-search",
        "M16 2v3",
        "M21 10.69V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h7.25",
        "m22 21-1.875-1.875",
        "M3 9h18",
        "M8 2v3",
        "M15 17a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z",
    )
    val Lonceng = ikon(
        "bell",
        "M10.268 21a2 2 0 0 0 3.464 0",
        "M3.262 15.326A1 1 0 0 0 4 17h16a1 1 0 0 0 .74-1.673C19.41 13.956 18 12.499 18 8A6 6 0 0 0 6 " +
            "8c0 4.499-1.411 5.956-2.738 7.326",
    )
    val Pet = ikon(
        "paw-print",
        "M9 4a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z",
        "M16 8a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z",
        "M18 16a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z",
        "M9 10a5 5 0 0 1 5 5v3.5a3.5 3.5 0 0 1-6.84 1.045q-.64-2.065-2.7-2.705A3.5 3.5 0 0 1 5.5 10Z",
    )
    val Data = ikon(
        "shield",
        "M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 " +
            "4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z",
    )
    val Info = ikon("info", "M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "M12 16v-4", "M12 8h.01")
    val Contoh = ikon(
        "users-round",
        "M14 21a6 6 0 0 0-12 0",
        "M22 17a6 6 0 0 0-6-6 4 4 0 1 0-3.2-6.4",
        "M4 11a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z",
    )
    val Tema = ikon(
        "moon",
        "M20.985 12.486a9 9 0 1 1-9.473-9.472c.405-.022.617.46.402.803a6 6 0 0 0 8.268 8.268c.344-.215.825-.004" +
            ".803.401",
    )
    val Keluar = ikon("log-out", "m16 17 5-5-5-5", "M21 12H9", "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4")
}

private fun ikon(nama: String, vararg garis: String): ImageVector =
    ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f).apply {
        garis.forEach {
            addPath(
                pathData = PathParser().parsePathString(it).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
