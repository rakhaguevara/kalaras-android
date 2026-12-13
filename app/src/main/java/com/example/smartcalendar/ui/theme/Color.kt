package com.example.smartcalendar.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.KategoriBeban

/** Color tokens from docs/DESIGN-PWA.md. Light only; dark mode is not part of the demo. */
object Warna {
    val primary = Color(0xFF2457D6)
    val onPrimary = Color(0xFFFFFFFF)
    val primaryContainer = Color(0xFFDEE8FD)
    val onPrimaryContainer = Color(0xFF0F2A6B)
    val ink = Color(0xFF14181D)
    val onInk = Color(0xFFFFFFFF)
    val sky = Color(0xFFCFE8FF)
    val onSky = Color(0xFF0B2E52)
    val mint = Color(0xFFC6F2C2)
    val onMint = Color(0xFF12400F)
    val ai = Color(0xFF6740D0)
    val onAi = Color(0xFFFFFFFF)
    val aiContainer = Color(0xFFEFE9FD)
    val onAiContainer = Color(0xFF35208A)
    val background = Color(0xFFF6F7F9)
    val surface = Color(0xFFFFFFFF)
    val surfaceAlt = Color(0xFFEDF0F4)
    val onSurface = Color(0xFF14181D)
    val onSurfaceMuted = Color(0xFF586271)
    val onTintMuted = Color(0xFF3E4756)
    val outline = Color(0xFFE2E6EC)
    val outlineStrong = Color(0xFF7C8696)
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

    val tintLavender = Color(0xFFEDE7FF) to Color(0xFFE2DAFB)
    val tintSky = Color(0xFFE3F0FF) to Color(0xFFD7E8FB)
    val tintPeach = Color(0xFFFFE9DC) to Color(0xFFFBDCCB)
    val tintMint = Color(0xFFDDF7EF) to Color(0xFFCFF1E6)
    val tintAmber = Color(0xFFFFF0D0) to Color(0xFFFCE5B5)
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
