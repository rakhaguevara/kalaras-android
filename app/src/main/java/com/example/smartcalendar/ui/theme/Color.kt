package com.example.smartcalendar.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.KategoriBeban

/** Color tokens from docs/DESIGN-ANDROID.md, one instance per theme. */
@Immutable
class Palet(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,

    /** Schedule card: full blue in light, dimmed in dark so it does not glare. */
    val jadwal: Color,
    val onJadwal: Color,
    val onJadwalMuted: Color,
    val ink: Color,
    val onInk: Color,
    val biru: Color,
    val onBiruMuted: Color,
    val biruMuda: Color,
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

    /** Landscape: the sky is [biru], then two rows of hills and the terraces in front. */
    val bukitJauh: Color,
    val bukitDekat: Color,
    val tanah: Color,
    val onTanah: Color,

    /** Top edge of a terrace per load band. */
    val tepiRingan: Color,
    val tepiPadat: Color,
    val tepiPenuh: Color,

    /** Busy hours of a friend; the user's own hours use [primary]. */
    val teman: Color,

    /** Time everyone in the group has free. */
    val kosongBersama: Color,
    val onKosongBersama: Color,

    /** Paper and tape of the sticky notes on Beranda. */
    val catatanTempel: List<Pair<Color, Color>>,
)

/** Strong color for the left bar and the quiet fill of an event block. */
data class WarnaKategori(val garis: Color, val isi: Color)

/** Container, text on container, and accent for the three status bands. */
data class WarnaStatus(val wadah: Color, val teks: Color, val aksen: Color)

val PaletTerang = Palet(
    primary = Color(0xFF2457D6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDFE8FC),
    onPrimaryContainer = Color(0xFF1C47B8),
    jadwal = Color(0xFF2457D6),
    onJadwal = Color(0xFFFFFFFF),
    onJadwalMuted = Color(0xFFDCE5FA),
    ink = Color(0xFF131A2B),
    onInk = Color(0xFFFFFFFF),
    biru = Color(0xFFCFDEFB),
    onBiruMuted = Color(0xFF33456B),
    biruMuda = Color(0xFFE6EDFD),
    ai = Color(0xFF6740D0),
    onAi = Color(0xFFFFFFFF),
    aiContainer = Color(0xFFEFE9FD),
    onAiContainer = Color(0xFF35208A),
    background = Color(0xFFF4F6FA),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFE9EFFC),
    onSurface = Color(0xFF131A2B),
    onSurfaceMuted = Color(0xFF4D5A72),
    outline = Color(0xFFDDE3EE),
    outlineStrong = Color(0xFF76829A),
    safe = Color(0xFF1E7A4F),
    safeContainer = Color(0xFFE3F3EA),
    onSafeContainer = Color(0xFF124D31),
    caution = Color(0xFF8A5300),
    cautionContainer = Color(0xFFFDF0D3),
    onCautionContainer = Color(0xFF6D4700),
    alert = Color(0xFFB3261E),
    alertContainer = Color(0xFFFBE4E1),
    onAlertContainer = Color(0xFF7A1812),
    nowLine = Color(0xFFC2571A),
    onNowLine = Color(0xFFFFFFFF),
    lewat = Color(0xFFC2571A),
    tahapSelesai = Color(0xFFD5EBB8),
    tahapBerjalan = Color(0xFFE2D6F8),
    tahapAkanDatang = Color(0xFFCBE3FA),
    kuliah = WarnaKategori(Color(0xFF2457D6), Color(0xFFE3EBFC)),
    organisasi = WarnaKategori(Color(0xFFC2571A), Color(0xFFFBE9DC)),
    kerja = WarnaKategori(Color(0xFF0F766E), Color(0xFFDDF1EE)),
    pribadi = WarnaKategori(Color(0xFF2D7D4F), Color(0xFFE0F1E7)),
    tugas = WarnaKategori(Color(0xFF8A4FC4), Color(0xFFF0E7FA)),
    bukitJauh = Color(0xFFB4CBF6),
    bukitDekat = Color(0xFF93B3F0),
    tanah = Color(0xFF1F3263),
    onTanah = Color(0xFFE6EDFD),
    tepiRingan = Color(0xFF5B8DF5),
    tepiPadat = Color(0xFFF2B33D),
    tepiPenuh = Color(0xFFE5533D),
    teman = Color(0xFF7683A3),
    kosongBersama = Color(0xFFBFE5C9),
    onKosongBersama = Color(0xFF124D31),
    catatanTempel = listOf(
        Color(0xFFFDE3DF) to Color(0xFFF3B9A8),
        Color(0xFFDFF0C6) to Color(0xFFB3D68A),
        Color(0xFFECE2FB) to Color(0xFFC3AEEA),
        Color(0xFFDCEBFB) to Color(0xFF9FC3EC),
    ),
)

val PaletGelap = Palet(
    primary = Color(0xFF8FB0FF),
    onPrimary = Color(0xFF0B1B3F),
    primaryContainer = Color(0xFF2A4278),
    onPrimaryContainer = Color(0xFFDCE6FF),
    jadwal = Color(0xFF1E2F5C),
    onJadwal = Color(0xFFEDF1F9),
    onJadwalMuted = Color(0xFFBCC9E6),
    ink = Color(0xFFEDF1F9),
    onInk = Color(0xFF131A2B),
    biru = Color(0xFF2B4A86),
    onBiruMuted = Color(0xFFC8D5F2),
    biruMuda = Color(0xFF22345A),
    ai = Color(0xFFBBA4FF),
    onAi = Color(0xFF22104D),
    aiContainer = Color(0xFF2E2653),
    onAiContainer = Color(0xFFDDD2FF),
    background = Color(0xFF0F1726),
    surface = Color(0xFF1A2539),
    surfaceAlt = Color(0xFF25324B),
    onSurface = Color(0xFFEDF1F9),
    onSurfaceMuted = Color(0xFFB2BDD2),
    outline = Color(0xFF303D57),
    outlineStrong = Color(0xFF8491AB),
    safe = Color(0xFF7BD3A3),
    safeContainer = Color(0xFF173B2B),
    onSafeContainer = Color(0xFFBDEBD1),
    caution = Color(0xFFF2BE5C),
    cautionContainer = Color(0xFF42310F),
    onCautionContainer = Color(0xFFFBE0AA),
    alert = Color(0xFFFF9C92),
    alertContainer = Color(0xFF4F201D),
    onAlertContainer = Color(0xFFFFD5D0),
    nowLine = Color(0xFFF0935A),
    onNowLine = Color(0xFF2B1204),
    lewat = Color(0xFFF0935A),
    tahapSelesai = Color(0xFF2F4A2C),
    tahapBerjalan = Color(0xFF40355E),
    tahapAkanDatang = Color(0xFF1D4656),
    kuliah = WarnaKategori(Color(0xFF8FB0FF), Color(0xFF2B427A)),
    organisasi = WarnaKategori(Color(0xFFF0935A), Color(0xFF4A2A18)),
    kerja = WarnaKategori(Color(0xFF5CC9BE), Color(0xFF143E3B)),
    pribadi = WarnaKategori(Color(0xFF7FCB9D), Color(0xFF1A3D2A)),
    tugas = WarnaKategori(Color(0xFFC79BF0), Color(0xFF38274F)),
    bukitJauh = Color(0xFF3B5C9E),
    bukitDekat = Color(0xFF24407A),
    tanah = Color(0xFF14203A),
    onTanah = Color(0xFFDCE5FA),
    tepiRingan = Color(0xFF8FB0FF),
    tepiPadat = Color(0xFFF2BE5C),
    tepiPenuh = Color(0xFFFF8A7A),
    teman = Color(0xFF5D6C90),
    kosongBersama = Color(0xFF2C6146),
    onKosongBersama = Color(0xFFD2F3DF),
    catatanTempel = listOf(
        Color(0xFF4C2F33) to Color(0xFF7E5052),
        Color(0xFF33462D) to Color(0xFF5A7A43),
        Color(0xFF3D3459) to Color(0xFF6A5596),
        Color(0xFF26405B) to Color(0xFF416C96),
    ),
)

internal val LocalPalet = staticCompositionLocalOf { PaletTerang }

/** The palette of the theme in use. */
val Warna: Palet
    @Composable
    @ReadOnlyComposable
    get() = LocalPalet.current

/** Dims the page behind the open add menu, and the labels written on it; the same in both themes. */
val WarnaTirai = Color(0xB80D1526)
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
