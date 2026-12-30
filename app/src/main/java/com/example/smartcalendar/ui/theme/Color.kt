package com.example.smartcalendar.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.KategoriBeban

/** Color tokens from docs/DESIGN-ANDROID.md. Light only; dark mode is not part of the demo. */
object Warna {
    val primary = Color(0xFF3A50A3)
    val onPrimary = Color(0xFFFFFFFF)
    val primaryContainer = Color(0xFFF3E68A)
    val onPrimaryContainer = Color(0xFF1F2126)
    val ink = Color(0xFF1F2126)
    val onInk = Color(0xFFFFFFFF)
    val onPrimaryMuted = Color(0xFFCBD5EF)
    val biru = Color(0xFF739CD2)
    val onBiruMuted = Color(0xFF1C2A47)
    val biruMuda = Color(0xFFC0E4F1)
    val ai = Color(0xFF6740D0)
    val onAi = Color(0xFFFFFFFF)
    val aiContainer = Color(0xFFEFE9FD)
    val onAiContainer = Color(0xFF35208A)
    val background = Color(0xFFF4F1EF)
    val surface = Color(0xFFFFFFFF)
    val surfaceAlt = Color(0xFFE8ECF4)
    val onSurface = Color(0xFF1F2126)
    val onSurfaceMuted = Color(0xFF595D68)
    val outline = Color(0xFFE0DFE2)
    val outlineStrong = Color(0xFF7D818C)
    val safe = Color(0xFF1E7A4F)
    val safeContainer = Color(0xFFE3F3EA)
    val onSafeContainer = Color(0xFF124D31)
    val caution = Color(0xFF8A5300)
    val cautionContainer = Color(0xFFFFF0D1)
    val onCautionContainer = Color(0xFF5C3700)
    val alert = Color(0xFFB3261E)
    val alertContainer = Color(0xFFFBE4E1)
    val onAlertContainer = Color(0xFF7A1812)
    val nowLine = Color(0xFFC2410C)
    val onNowLine = Color(0xFFFFFFFF)

    val tintPeach = Color(0xFFFFE9DC) to Color(0xFFFBDCCB)
}

/** Strong color for the left bar and the pale fill of an event block. */
data class WarnaKategori(val garis: Color, val isi: Color)

fun KategoriAcara.warna(): WarnaKategori = when (this) {
    KategoriAcara.KULIAH -> WarnaKategori(Color(0xFF2F6DB5), Color(0xFFE3EDF9))
    KategoriAcara.ORGANISASI -> WarnaKategori(Color(0xFFC2570C), Color(0xFFFBE9DC))
    KategoriAcara.KERJA -> WarnaKategori(Color(0xFF0F766E), Color(0xFFDDF1EE))
    KategoriAcara.PRIBADI -> WarnaKategori(Color(0xFF6B7A2A), Color(0xFFEEF1DC))
    KategoriAcara.TUGAS -> WarnaKategori(Color(0xFFB83280), Color(0xFFF8E3EE))
}

/** Container, text on container, and accent for the three status bands. */
data class WarnaStatus(val wadah: Color, val teks: Color, val aksen: Color)

val StatusAman = WarnaStatus(Warna.safeContainer, Warna.onSafeContainer, Warna.safe)
val StatusPadat = WarnaStatus(Warna.cautionContainer, Warna.onCautionContainer, Warna.caution)
val StatusBentrok = WarnaStatus(Warna.alertContainer, Warna.onAlertContainer, Warna.alert)

fun KategoriBeban.warna(): WarnaStatus = when (this) {
    KategoriBeban.RINGAN -> StatusAman
    KategoriBeban.PADAT -> StatusPadat
    KategoriBeban.OVERLOAD -> StatusBentrok
}
