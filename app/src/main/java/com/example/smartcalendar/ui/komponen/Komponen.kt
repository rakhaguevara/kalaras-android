package com.example.smartcalendar.ui.komponen

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.Keputusan
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Palet
import com.example.smartcalendar.ui.theme.StatusAman
import com.example.smartcalendar.ui.theme.StatusBentrok
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.WarnaStatus
import com.example.smartcalendar.ui.theme.warna

// Buttons

private val RADIUS_TOMBOL = 16.dp
private val TEBAL_TOMBOL = 4.dp

/** A chunky button: it stands on a darker edge and sinks onto it while pressed. */
@Composable
private fun TombolTebal(
    onClick: () -> Unit,
    modifier: Modifier,
    aktif: Boolean,
    isi: Color,
    warnaTeks: Color,
    tepi: Color = isi.sisiGelap(),
    garis: BorderStroke? = null,
    konten: @Composable RowScope.() -> Unit,
) {
    val sentuhan = remember { MutableInteractionSource() }
    val ditekan by sentuhan.collectIsPressedAsState()
    val turun by animateDpAsState(if (ditekan) TEBAL_TOMBOL else 0.dp, tween(70), label = "tombol")
    Button(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier
            .padding(bottom = TEBAL_TOMBOL)
            .offset { IntOffset(0, turun.roundToPx()) }
            .drawBehind {
                if (!aktif) return@drawBehind
                val letak = Offset(0f, (TEBAL_TOMBOL - turun).toPx())
                drawRoundRect(tepi, letak, size, CornerRadius(RADIUS_TOMBOL.toPx()))
            }
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(RADIUS_TOMBOL),
        border = garis,
        colors = ButtonDefaults.buttonColors(containerColor = isi, contentColor = warnaTeks),
        contentPadding = PaddingValues(horizontal = 20.dp),
        interactionSource = sentuhan,
        content = konten,
    )
}

@Composable
fun TombolUtama(teks: String, onClick: () -> Unit, modifier: Modifier = Modifier, aktif: Boolean = true) {
    TombolTebal(onClick, modifier, aktif, Warna.primary, Warna.onPrimary) {
        Text(teks, style = MaterialTheme.typography.labelLarge)
    }
}

enum class NadaLembut { KUNING, LEMBUT }

@Composable
fun TombolLembut(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    nada: NadaLembut = NadaLembut.LEMBUT,
    aktif: Boolean = true,
) {
    val isi = when (nada) {
        NadaLembut.KUNING -> Warna.primaryContainer
        NadaLembut.LEMBUT -> Warna.langitMuda
    }
    TombolTebal(onClick, modifier, aktif, isi, Warna.ink, tepi = Warna.outline) {
        Text(teks, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun TombolSekunder(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null,
    aktif: Boolean = true,
) {
    val garis = BorderStroke(2.dp, Warna.outline)
    TombolTebal(onClick, modifier, aktif, Warna.surface, Warna.onSurface, tepi = Warna.outline, garis = garis) {
        if (ikon != null) {
            Icon(ikon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(teks, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun TombolTeks(teks: String, onClick: () -> Unit, modifier: Modifier = Modifier, warna: Color = Warna.primary) {
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 44.dp)) {
        Text(teks, style = MaterialTheme.typography.labelLarge, color = warna)
    }
}

// Surfaces

@Composable
fun KartuPermukaan(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    isi: @Composable () -> Unit,
) {
    Box(
        modifier
            .alas(Warna.outline, 20.dp, 3.dp)
            .clip(Bentuk.lg)
            .background(Warna.surface)
            .border(2.dp, Warna.outline, Bentuk.lg)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(padding),
    ) { isi() }
}

/** Brown surface for the schedule; text and icons inside default to [Palet.onJadwal]. */
@Composable
fun KartuJadwal(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    isi: @Composable () -> Unit,
) {
    Box(
        modifier
            .timbulBulat(Warna.jadwal, 20.dp)
            .clip(Bentuk.lg)
            .background(Warna.jadwal)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(padding),
    ) { CompositionLocalProvider(LocalContentColor provides Warna.onJadwal, content = isi) }
}

private val LERENG = 22.dp

/** The ear of a folder: round at the top left, slanted at the right. */
private val BentukTelinga = GenericShape { ukuran, _ ->
    val sudut = ukuran.height / 3
    moveTo(0f, ukuran.height)
    lineTo(0f, sudut)
    quadraticTo(0f, 0f, sudut, 0f)
    lineTo(ukuran.width - ukuran.height * 0.7f, 0f)
    lineTo(ukuran.width, ukuran.height)
    close()
}

private val TEBAL_MAP = 6.dp

/**
 * Card shaped like a folder with depth: the back with its ear, a sheet of paper, and the front flap.
 * [judul] is on the slanted ear, [sudut] on the page next to it.
 */
@Composable
fun KartuMap(
    judul: String,
    modifier: Modifier = Modifier,
    warna: Color = Warna.langit,
    sudut: @Composable () -> Unit,
    isi: @Composable ColumnScope.() -> Unit,
) {
    val belakang = lerp(warna, Color.Black, 0.14f)
    val sisi = warna.sisiGelap()
    val kertas = Warna.surface
    Column(modifier.padding(bottom = TEBAL_MAP)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(
                judul,
                style = MaterialTheme.typography.labelLarge,
                color = Warna.ink,
                modifier = Modifier
                    .clip(BentukTelinga)
                    .background(belakang)
                    .padding(start = 14.dp, end = 14.dp + LERENG, top = 7.dp, bottom = 7.dp),
            )
            Box(Modifier.weight(1f).padding(bottom = 10.dp), contentAlignment = Alignment.CenterEnd) { sudut() }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    val lengkung = CornerRadius(20.dp.toPx())
                    val bibir = 12.dp.toPx()
                    // Back, paper, then the front flap lifted off its own thickness.
                    drawRoundRect(belakang, size = Size(size.width, bibir * 3), cornerRadius = lengkung)
                    drawRect(belakang, size = Size(size.width / 2, bibir))
                    drawRoundRect(
                        kertas,
                        topLeft = Offset(10.dp.toPx(), 4.dp.toPx()),
                        size = Size(size.width - 20.dp.toPx(), bibir * 2),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                    )
                    val depan = Size(size.width, size.height - bibir)
                    drawRoundRect(sisi, Offset(0f, bibir + TEBAL_MAP.toPx()), depan, lengkung)
                    drawRoundRect(warna, Offset(0f, bibir), depan, lengkung)
                }
                .padding(start = 14.dp, end = 14.dp, top = 26.dp, bottom = 14.dp),
            content = isi,
        )
    }
}

/** Week score with its band, one line of context, and Laras; goes inside [KartuMap]. */
@Composable
fun RingkasanSkor(skor: Int, keterangan: String) {
    val kategori = kategori(skor)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("$skor", style = MaterialTheme.typography.displayMedium, color = Warna.ink)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ChipBeban(skor, kategori, tampilkanSkor = false)
            Text(keterangan, style = MaterialTheme.typography.bodyMedium, color = Warna.onLangitMuted)
        }
        Laras(kategori.gambar(), Modifier.size(96.dp))
    }
}

// shortcut: avatars of the demo friends by initials, until members pick and save their own.
private val AVATAR = mapOf(
    "DN" to R.drawable.avatar_hijab,
    "AL" to R.drawable.avatar_kacamata,
    "SR" to R.drawable.avatar_ekor_kuda,
    "BM" to R.drawable.avatar_hoodie,
    "ND" to R.drawable.avatar_bob,
)

/** A person's picture, or their initials; the user is [aku]. Decorative: the name is always next to it. */
@Composable
fun LingkaranOrang(inisial: String, modifier: Modifier = Modifier, aku: Boolean = false) {
    Box(
        modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (aku) Warna.primary else Warna.primaryContainer)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        val avatar = AVATAR[inisial].takeUnless { aku }
        if (avatar != null) {
            Image(painterResource(avatar), contentDescription = null, Modifier.fillMaxSize().padding(top = 3.dp))
            return@Box
        }
        Text(
            inisial,
            style = MaterialTheme.typography.labelMedium,
            color = if (aku) Warna.onPrimary else Warna.onPrimaryContainer,
        )
    }
}

// Status

fun KategoriBeban.ikon(): ImageVector = when (this) {
    KategoriBeban.RINGAN -> Ikon.Aman
    KategoriBeban.PADAT -> Ikon.Segitiga
    KategoriBeban.OVERLOAD -> Ikon.Seru
}

@Composable
@ReadOnlyComposable
fun Keputusan.status(): WarnaStatus = when (this) {
    Keputusan.AMAN -> StatusAman
    Keputusan.BISA_DENGAN_SYARAT -> StatusPadat
    Keputusan.PERTIMBANGKAN_ULANG -> StatusBentrok
}

fun Keputusan.ikon(): ImageVector = when (this) {
    Keputusan.AMAN -> Ikon.Aman
    Keputusan.BISA_DENGAN_SYARAT -> Ikon.Segitiga
    Keputusan.PERTIMBANGKAN_ULANG -> Ikon.Seru
}

/** Load chip: icon, score, and the band word; never a bare number (load-*). */
@Composable
fun ChipBeban(skor: Int, kategori: KategoriBeban, modifier: Modifier = Modifier, tampilkanSkor: Boolean = true) {
    val warna = kategori.warna()
    Row(
        modifier.clip(Bentuk.xs).background(warna.wadah).padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(kategori.ikon(), contentDescription = null, tint = warna.aksen, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            if (tampilkanSkor) "$skor ${kategori.label}" else kategori.label,
            style = MaterialTheme.typography.labelSmall,
            color = warna.teks,
        )
    }
}

/** Status footer under a card (status-footer-*): icon, word, optional action on the right. */
@Composable
fun KakiStatus(
    status: WarnaStatus,
    ikon: ImageVector,
    teks: String,
    modifier: Modifier = Modifier,
    aksi: Pair<String, () -> Unit>? = null,
) {
    Row(
        modifier.fillMaxWidth().clip(Bentuk.md).background(status.wadah).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(ikon, contentDescription = null, tint = status.aksen, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(teks, style = MaterialTheme.typography.labelLarge, color = status.teks, modifier = Modifier.weight(1f))
        if (aksi != null) {
            Text(
                aksi.first,
                style = MaterialTheme.typography.labelLarge,
                color = status.teks,
                modifier = Modifier.clip(Bentuk.sm).clickable(role = Role.Button, onClick = aksi.second).padding(6.dp),
            )
        }
    }
}

// AI

/** Small purple badge marking AI content or an AI entry point ("AI", "Baru"). */
@Composable
fun LencanaAi(teks: String = "AI", modifier: Modifier = Modifier) {
    Row(
        modifier.clip(Bentuk.xs).background(Warna.ai).padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Ikon.Kilau, contentDescription = null, tint = Warna.onAi, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(teks, style = MaterialTheme.typography.labelSmall, color = Warna.onAi)
    }
}

/** AI note block (ai-note): always visually separate from engine results. */
@Composable
fun BlokAi(judul: String, modifier: Modifier = Modifier, isi: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().clip(Bentuk.md).background(Warna.aiContainer).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Ikon.Kilau, contentDescription = null, tint = Warna.ai, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(judul, style = MaterialTheme.typography.labelLarge, color = Warna.ai)
        }
        Spacer(Modifier.height(6.dp))
        isi()
    }
}

/** Spinner with a label, for work that is not the AI. */
@Composable
fun Memuat(teks: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(Modifier.size(22.dp), color = Warna.primary, strokeWidth = 2.5.dp)
        Spacer(Modifier.width(12.dp))
        Text(teks, style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted)
    }
}

/** "AI sedang menyusun" skeleton with Laras at work, instead of a bare spinner. */
@Composable
fun KerangkaAi(teks: String = "AI sedang menyusun…", baris: Int = 3, gerak: GerakLaras = GerakLaras.MIKIR) {
    val denyut by rememberInfiniteTransition(label = "kerangka").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "denyut",
    )
    LarasBergerak(gerak, Modifier.fillMaxWidth().height(170.dp).wrapContentWidth().aspectRatio(1f))
    BlokAi(teks) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LinearProgressIndicator(Modifier.fillMaxWidth(), color = Warna.ai)
            repeat(baris) { indeks ->
                Box(
                    Modifier
                        .fillMaxWidth(if (indeks == baris - 1) 0.6f else 1f)
                        .height(12.dp)
                        .clip(Bentuk.sm)
                        .background(Warna.surface.copy(alpha = denyut)),
                )
            }
        }
    }
}

// Drawing helpers

/** Dashed rounded border for drafts. */
fun Modifier.garisPutus(warna: Color, radius: Dp = 12.dp): Modifier = drawBehind {
    val radiusPx = radius.toPx()
    drawRoundRect(
        color = warna,
        cornerRadius = CornerRadius(radiusPx, radiusPx),
        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
    )
}

/** Thin diagonal hatching, the non-color marker for Overload on the heatmap. */
fun Modifier.arsir(warna: Color): Modifier = drawBehind {
    val jarak = 7.dp.toPx()
    clipRect {
        var x = -size.height
        while (x < size.width) {
            drawLine(warna, Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = 1.dp.toPx())
            x += jarak
        }
    }
}

/** Choice inside a form: a track with the active part filled. Views of a page use [TabTeks]. */
@Composable
fun <T> KontrolSegmen(
    pilihan: List<Pair<T, String>>,
    terpilih: T,
    onPilih: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.clip(Bentuk.md).background(Warna.surface).border(2.dp, Warna.outline, Bentuk.md).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        pilihan.forEach { (nilai, teks) ->
            val aktif = nilai == terpilih
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (aktif) Warna.primary else Color.Transparent)
                    .clickable(role = Role.Tab) { onPilih(nilai) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    teks,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (aktif) Warna.onPrimary else Warna.onSurfaceMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Views of one page as words with a line under the active one. */
@Composable
fun <T> TabTeks(pilihan: List<Pair<T, String>>, terpilih: T, onPilih: (T) -> Unit, modifier: Modifier = Modifier) {
    val warnaGaris = Warna.ink.copy(alpha = 0.15f)
    Row(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val tebal = 1.dp.toPx()
                drawLine(warnaGaris, Offset(0f, size.height), Offset(size.width, size.height), tebal)
            }
            .horizontalScroll(rememberScrollState())
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        pilihan.forEach { (nilai, teks) ->
            val aktif = nilai == terpilih
            val garis by animateFloatAsState(if (aktif) 1f else 0f, label = "garis tab")
            val warna = Warna.primary
            Box(
                Modifier
                    .heightIn(min = 48.dp)
                    .selectable(aktif, role = Role.Tab) { onPilih(nilai) }
                    .drawBehind {
                        val ukuran = Size(size.width * garis, 3.dp.toPx())
                        drawRect(warna, Offset(0f, size.height - ukuran.height), ukuran)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    teks,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (aktif) Warna.ink else Warna.onLangitMuted,
                )
            }
        }
    }
}

/** Selectable chip used for categories, days, and time slots (chip-slot). */
@Composable
fun ChipPilih(
    teks: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null,
) {
    Row(
        modifier
            .heightIn(min = 40.dp)
            .clip(Bentuk.md)
            .background(if (terpilih) Warna.primaryContainer else Warna.surface)
            .border(2.dp, if (terpilih) Warna.primary else Warna.outline, Bentuk.md)
            .clickable(role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (ikon != null) {
            Icon(
                ikon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (terpilih) Warna.onPrimaryContainer else Warna.onSurfaceMuted,
            )
            Spacer(Modifier.width(6.dp))
        } else if (terpilih) {
            Icon(
                Ikon.Centang,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Warna.onPrimaryContainer,
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            teks,
            style = MaterialTheme.typography.labelLarge,
            color = if (terpilih) Warna.onPrimaryContainer else Warna.onSurface,
        )
    }
}

/** Grabber for bottom sheets: 36x4 in the top center. */
@Composable
fun Pegangan() {
    Box(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(36.dp, 4.dp).clip(Bentuk.pil).background(Warna.outlineStrong.copy(alpha = 0.5f)))
    }
}

/** Title row of a bottom sheet with a close button. */
@Composable
fun KepalaLembar(judul: String, onTutup: () -> Unit) {
    Row(Modifier.padding(start = 20.dp, end = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(judul, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        IconButton(onTutup) { Icon(Ikon.Tutup, contentDescription = "Tutup") }
    }
}

/** A value with minus and plus; [keterangan] is one short line under the name. */
@Composable
fun Pengatur(judul: String, nilai: String, keterangan: String?, onKurang: () -> Unit, onTambah: () -> Unit) {
    Row(Modifier.heightIn(min = 68.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(judul, style = MaterialTheme.typography.titleMedium)
            if (keterangan != null) {
                Text(keterangan, style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
            }
        }
        TombolPengatur(Ikon.Kurang, "Kurangi $judul", onKurang)
        Text(
            nilai,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 80.dp).padding(horizontal = 8.dp),
        )
        TombolPengatur(Ikon.Tambah, "Tambah $judul", onTambah)
    }
}

@Composable
private fun TombolPengatur(ikon: ImageVector, keterangan: String, onClick: () -> Unit) {
    FilledIconButton(
        onClick,
        Modifier.size(48.dp),
        shape = Bentuk.md,
        colors = IconButtonDefaults.filledIconButtonColors(Warna.primaryContainer, Warna.onPrimaryContainer),
    ) { Icon(ikon, contentDescription = keterangan) }
}

/** One setting that is on or off; the whole row is the switch. */
@Composable
fun BarisSaklar(judul: String, keterangan: String?, aktif: Boolean, onUbah: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(aktif, role = Role.Switch, onValueChange = onUbah),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(judul, style = MaterialTheme.typography.titleMedium)
            if (keterangan != null) {
                Text(keterangan, style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
            }
        }
        Switch(aktif, onCheckedChange = null, modifier = Modifier.padding(start = 12.dp))
    }
}

/** "Seberapa berat harimu?" on a 1 to 5 scale, with words at both ends and for the answer. */
@Composable
fun PilihanCheckin(terpilih: TingkatCheckin?, onPilih: (TingkatCheckin) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TingkatCheckin.entries.forEach { tingkat ->
                val aktif = tingkat == terpilih
                Box(
                    Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(Bentuk.md)
                        .background(if (aktif) Warna.primary else Warna.surfaceAlt)
                        .selectable(aktif, role = Role.RadioButton) { onPilih(tingkat) }
                        .semantics { contentDescription = "${tingkat.nilai}, ${tingkat.label}" },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${tingkat.nilai}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (aktif) Warna.onPrimary else Warna.onSurface,
                        modifier = Modifier.clearAndSetSemantics { },
                    )
                }
            }
        }
        Row {
            val gaya = MaterialTheme.typography.bodySmall
            Text("Sangat ringan", style = gaya, color = Warna.onSurfaceMuted, modifier = Modifier.weight(1f))
            Text("Sangat berat", style = gaya, color = Warna.onSurfaceMuted)
        }
    }
}

/** Outlined text field colors shared by every form. */
@Composable
fun warnaInput() = OutlinedTextFieldDefaults.colors(
    unfocusedBorderColor = Warna.outlineStrong,
    focusedBorderColor = Warna.primary,
    unfocusedContainerColor = Warna.surface,
    focusedContainerColor = Warna.surface,
)
