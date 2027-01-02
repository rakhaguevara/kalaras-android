package com.example.smartcalendar.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.Prioritas

/** Color tokens from docs/DESIGN-ANDROID.md, taken from the colors of the mascot; one instance per theme. */
@Immutable
class Palet(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,

    /** Schedule card: full brown in light, dimmed in dark so it does not glare. */
    val jadwal: Color,
    val onJadwal: Color,
    val onJadwalMuted: Color,
    val ink: Color,
    val onInk: Color,
    val langit: Color,
    val onLangitMuted: Color,
    val langitMuda: Color,
    val ai: Color,
    val onAi: Color,
    val aiContainer: Color,
    val onAiContainer: Color,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val outline: Color,
    val outlineStrong: Color,
    val safe: Color,
    val safeContainer: Color,
    val onSafeContainer: Color,
    val caution: Color,
    val cautionContainer: Color,
    val onCautionContainer: Color,
    val alert: Color,
    val alertContainer: Color,
    val onAlertContainer: Color,
    val nowLine: Color,
    val onNowLine: Color,

    /** Hours over the capacity. */
    val lewat: Color,

    /** Task cards by stage. */
    val tahapSelesai: Color,
    val tahapBerjalan: Color,
    val tahapAkanDatang: Color,

    val kuliah: WarnaKategori,
    val organisasi: WarnaKategori,
    val kerja: WarnaKategori,
    val pribadi: WarnaKategori,
    val tugas: WarnaKategori,

    /** The dirt terraces in front of the landscape. */
    val tanah: Color,
    val onTanah: Color,

    /** The orange on Laras's head: the add button. */
    val jeruk: Color,
    val onJeruk: Color,

    /** Grass on a terrace per load band. */
    val tepiRingan: Color,
    val tepiPadat: Color,
    val tepiPenuh: Color,

    /** Busy hours of a friend; the user's own hours use [primary]. */
    val teman: Color,

    /** Time everyone in the group has free. */
    val kosongBersama: Color,
    val onKosongBersama: Color,

    /** Paper and tape of loose notes: week calendar widget and onboarding. */
    val catatanTempel: List<Pair<Color, Color>>,

    /** Task notes, colored by priority. */
    val catatanTinggi: WarnaCatatan,
    val catatanSedang: WarnaCatatan,
    val catatanRendah: WarnaCatatan,
)

/** One task note: [aksen] writes on the paper and fills the badge, [diAksen] writes on the badge. */
data class WarnaCatatan(val kertas: Color, val lipatan: Color, val aksen: Color, val selotip: Color, val diAksen: Color)

/** Strong color for the left bar and the quiet fill of an event block. */
data class WarnaKategori(val garis: Color, val isi: Color)

/** Container, text on container, and accent for the three status bands. */
data class WarnaStatus(val wadah: Color, val teks: Color, val aksen: Color)

val PaletTerang = Palet(
    primary = Color(0xFF8A4B1F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFBE0BD),
    onPrimaryContainer = Color(0xFF4A2A18),
    jadwal = Color(0xFF9A5E2B),
    onJadwal = Color(0xFFFFFFFF),
    onJadwalMuted = Color(0xFFFFEEDC),
    ink = Color(0xFF33231A),
    onInk = Color(0xFFFFF8EE),
    langit = Color(0xFFFFE7C2),
    onLangitMuted = Color(0xFF4A3A30),
    langitMuda = Color(0xFFFCEBD0),
    ai = Color(0xFF6740D0),
    onAi = Color(0xFFFFFFFF),
    aiContainer = Color(0xFFEFE9FD),
    onAiContainer = Color(0xFF35208A),
    background = Color(0xFFFFF8EE),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFF8EDDD),
    onSurface = Color(0xFF33231A),
    onSurfaceMuted = Color(0xFF6F5A4B),
    outline = Color(0xFFEADBC6),
    outlineStrong = Color(0xFF957E6D),
    safe = Color(0xFF71951E),
    safeContainer = Color(0xFFEBF2D3),
    onSafeContainer = Color(0xFF3E5210),
    caution = Color(0xFF8A5200),
    cautionContainer = Color(0xFFFFEFC7),
    onCautionContainer = Color(0xFF6B4200),
    alert = Color(0xFFBC0202),
    alertContainer = Color(0xFFFBE2E2),
    onAlertContainer = Color(0xFF850101),
    nowLine = Color(0xFFC25A00),
    onNowLine = Color(0xFFFFFFFF),
    lewat = Color(0xFFC25A00),
    tahapSelesai = Color(0xFFE3ECBD),
    tahapBerjalan = Color(0xFFFCE3C2),
    tahapAkanDatang = Color(0xFFEDE5DA),
    kuliah = WarnaKategori(Color(0xFF8A4B1F), Color(0xFFF6E3D0)),
    organisasi = WarnaKategori(Color(0xFF8A3F86), Color(0xFFF5E1F3)),
    kerja = WarnaKategori(Color(0xFF155E8C), Color(0xFFD9F0FF)),
    pribadi = WarnaKategori(Color(0xFF587516), Color(0xFFEBF2D3)),
    tugas = WarnaKategori(Color(0xFFB93636), Color(0xFFF9E4E4)),
    tanah = Color(0xFF8A5427),
    onTanah = Color(0xFFFFF3E2),
    jeruk = Color(0xFFF5931E),
    onJeruk = Color(0xFF33231A),
    tepiRingan = Color(0xFF71951E),
    tepiPadat = Color(0xFFF5B02E),
    tepiPenuh = Color(0xFFE00000),
    teman = Color(0xFFBBA999),
    kosongBersama = Color(0xFFD7E6A8),
    onKosongBersama = Color(0xFF364709),
    catatanTempel = listOf(
        Color(0xFFFFEFB8) to Color(0xFFF5C842),
        Color(0xFFF9DCDC) to Color(0xFFE29A9A),
        Color(0xFFE3ECBD) to Color(0xFFBDD07F),
        Color(0xFFEEE5FB) to Color(0xFFCDB9EF),
    ),
    catatanTinggi = WarnaCatatan(
        Color(0xFFFFF0BD), Color(0xFFE7C87A), Color(0xFFBC0202), Color(0xFFD1994F), Color(0xFFFFFFFF),
    ),
    catatanSedang = WarnaCatatan(
        Color(0xFF97D7FF), Color(0xFF6DBDEE), Color(0xFF0E3C62), Color(0xFF4C9FD6), Color(0xFFFFFFFF),
    ),
    catatanRendah = WarnaCatatan(
        Color(0xFFE3ECBD), Color(0xFFBDD07F), Color(0xFF44590F), Color(0xFF71951E), Color(0xFFFFFFFF),
    ),
)

val PaletGelap = Palet(
    primary = Color(0xFFF0B47A),
    onPrimary = Color(0xFF3A1F0A),
    primaryContainer = Color(0xFF5C3A20),
    onPrimaryContainer = Color(0xFFFFE3C7),
    jadwal = Color(0xFF6B4122),
    onJadwal = Color(0xFFF8F1E7),
    onJadwalMuted = Color(0xFFEED8C0),
    ink = Color(0xFFF8F1E7),
    onInk = Color(0xFF241A13),
    langit = Color(0xFF3B2A1E),
    onLangitMuted = Color(0xFFE8D5C2),
    langitMuda = Color(0xFF33241A),
    ai = Color(0xFFBBA4FF),
    onAi = Color(0xFF22104D),
    aiContainer = Color(0xFF2E2653),
    onAiContainer = Color(0xFFDDD2FF),
    background = Color(0xFF1B1410),
    surface = Color(0xFF281E17),
    surfaceAlt = Color(0xFF3A2C21),
    onSurface = Color(0xFFF8F1E7),
    onSurfaceMuted = Color(0xFFCFBEAF),
    outline = Color(0xFF4A392C),
    outlineStrong = Color(0xFFA08C7C),
    safe = Color(0xFFA9C95C),
    safeContainer = Color(0xFF2B3710),
    onSafeContainer = Color(0xFFDAEAA8),
    caution = Color(0xFFF2BE5C),
    cautionContainer = Color(0xFF45330F),
    onCautionContainer = Color(0xFFFBE0AA),
    alert = Color(0xFFFF9191),
    alertContainer = Color(0xFF541414),
    onAlertContainer = Color(0xFFFFD6D6),
    nowLine = Color(0xFFF7A15C),
    onNowLine = Color(0xFF2B1204),
    lewat = Color(0xFFF7A15C),
    tahapSelesai = Color(0xFF35431A),
    tahapBerjalan = Color(0xFF4D3A22),
    tahapAkanDatang = Color(0xFF3D342B),
    kuliah = WarnaKategori(Color(0xFFF0B47A), Color(0xFF5C3A20)),
    organisasi = WarnaKategori(Color(0xFFE59BE0), Color(0xFF49273F)),
    kerja = WarnaKategori(Color(0xFF97D7FF), Color(0xFF133B57)),
    pribadi = WarnaKategori(Color(0xFFA9C95C), Color(0xFF2B3710)),
    tugas = WarnaKategori(Color(0xFFF29C9C), Color(0xFF4A1B1B)),
    tanah = Color(0xFF4A2E1C),
    onTanah = Color(0xFFF6E6D2),
    jeruk = Color(0xFFF5931E),
    onJeruk = Color(0xFF33231A),
    tepiRingan = Color(0xFF8CB030),
    tepiPadat = Color(0xFFF2BE5C),
    tepiPenuh = Color(0xFFE00000),
    teman = Color(0xFF7D6B5D),
    kosongBersama = Color(0xFF47590F),
    onKosongBersama = Color(0xFFE4F0BA),
    catatanTempel = listOf(
        Color(0xFF4A3E1E) to Color(0xFF7A6530),
        Color(0xFF4A2424) to Color(0xFF864040),
        Color(0xFF35421A) to Color(0xFF5C7322),
        Color(0xFF3B3056) to Color(0xFF65548F),
    ),
    catatanTinggi = WarnaCatatan(
        Color(0xFF4A3E1E), Color(0xFF6E5A28), Color(0xFFFFA8A0), Color(0xFF8F7636), Color(0xFF3D0808),
    ),
    catatanSedang = WarnaCatatan(
        Color(0xFF1C4565), Color(0xFF2B5D85), Color(0xFF97D7FF), Color(0xFF4C8FBE), Color(0xFF0A2338),
    ),
    catatanRendah = WarnaCatatan(
        Color(0xFF35421A), Color(0xFF4B5D22), Color(0xFFCEE49C), Color(0xFF71951E), Color(0xFF1C2606),
    ),
)

internal val LocalPalet = staticCompositionLocalOf { PaletTerang }

/** The palette of the theme in use. */
val Warna: Palet
    @Composable
    @ReadOnlyComposable
    get() = LocalPalet.current

/** The top edge of the pemandangan_* pictures: morning and evening, midday, night. */
internal val LangitHangat = Color(0xFFDBB48D)
internal val LangitSiang = Color(0xFF89DCE9)
internal val LangitMalam = Color(0xFF16265C)

/** Dims the page behind the open add menu, and the labels written on it; the same in both themes. */
val WarnaTirai = Color(0xB81F130B)
val WarnaDiAtasTirai = Color.White

@Composable
@ReadOnlyComposable
fun KategoriAcara.warna(): WarnaKategori = Warna.kategori(this)

@Composable
@ReadOnlyComposable
fun KategoriBeban.warna(): WarnaStatus = Warna.status(this)

@Composable
@ReadOnlyComposable
fun KategoriBeban.tepi(): Color = Warna.tepi(this)

/** Outside the screens (widgets) the palette is passed in by hand. */
fun Palet.status(kategori: KategoriBeban): WarnaStatus = when (kategori) {
    KategoriBeban.RINGAN -> WarnaStatus(safeContainer, onSafeContainer, safe)
    KategoriBeban.PADAT -> WarnaStatus(cautionContainer, onCautionContainer, caution)
    KategoriBeban.OVERLOAD -> WarnaStatus(alertContainer, onAlertContainer, alert)
}

fun Palet.tepi(kategori: KategoriBeban): Color = when (kategori) {
    KategoriBeban.RINGAN -> tepiRingan
    KategoriBeban.PADAT -> tepiPadat
    KategoriBeban.OVERLOAD -> tepiPenuh
}

fun Palet.catatan(prioritas: Prioritas): WarnaCatatan = when (prioritas) {
    Prioritas.TINGGI -> catatanTinggi
    Prioritas.SEDANG -> catatanSedang
    Prioritas.RENDAH -> catatanRendah
}

fun Palet.kategori(kategori: KategoriAcara): WarnaKategori = when (kategori) {
    KategoriAcara.KULIAH -> kuliah
    KategoriAcara.ORGANISASI -> organisasi
    KategoriAcara.KERJA -> kerja
    KategoriAcara.PRIBADI -> pribadi
    KategoriAcara.TUGAS -> tugas
}

val StatusAman: WarnaStatus
    @Composable
    @ReadOnlyComposable
    get() = KategoriBeban.RINGAN.warna()

val StatusPadat: WarnaStatus
    @Composable
    @ReadOnlyComposable
    get() = KategoriBeban.PADAT.warna()

val StatusBentrok: WarnaStatus
    @Composable
    @ReadOnlyComposable
    get() = KategoriBeban.OVERLOAD.warna()
