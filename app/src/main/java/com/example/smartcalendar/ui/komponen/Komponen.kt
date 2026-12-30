package com.example.smartcalendar.ui.komponen

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.Keputusan
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusAman
import com.example.smartcalendar.ui.theme.StatusBentrok
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.WarnaStatus
import com.example.smartcalendar.ui.theme.warna

// Buttons

@Composable
fun TombolUtama(teks: String, onClick: () -> Unit, modifier: Modifier = Modifier, aktif: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier.heightIn(min = 48.dp),
        shape = Bentuk.pil,
        colors = ButtonDefaults.buttonColors(containerColor = Warna.primary, contentColor = Warna.onPrimary),
        contentPadding = PaddingValues(horizontal = 20.dp),
    ) { Text(teks, style = MaterialTheme.typography.labelLarge) }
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
        NadaLembut.LEMBUT -> Warna.biruMuda
    }
    Button(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier.heightIn(min = 48.dp),
        shape = Bentuk.pil,
        colors = ButtonDefaults.buttonColors(containerColor = isi, contentColor = Warna.ink),
        contentPadding = PaddingValues(horizontal = 20.dp),
    ) { Text(teks, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun TombolSekunder(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null,
    aktif: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier.heightIn(min = 44.dp),
        shape = Bentuk.pil,
        border = BorderStroke(1.dp, if (aktif) Warna.outlineStrong else Warna.outline),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Warna.surface, contentColor = Warna.onSurface),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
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
            .clip(Bentuk.lg)
            .background(Warna.surface)
            .border(1.dp, Warna.outline, Bentuk.lg)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(padding),
    ) { isi() }
}

/** Dark blue surface for the schedule; text and icons inside default to white. */
@Composable
fun KartuJadwal(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    isi: @Composable () -> Unit,
) {
    Box(
        modifier
            .clip(Bentuk.lg)
            .background(Warna.primary)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(padding),
    ) { CompositionLocalProvider(LocalContentColor provides Warna.onPrimary, content = isi) }
}

/** Blue card shaped like a folder: [sudut] sits in the notch at the top right, on the page background. */
@Composable
fun KartuMap(
    judul: String,
    modifier: Modifier = Modifier,
    sudut: @Composable () -> Unit,
    isi: @Composable ColumnScope.() -> Unit,
) {
    var takik by remember { mutableStateOf(IntSize.Zero) }
    Column(
        // The notch size is read while drawing, after layout, so the first frame is already right.
        modifier.drawBehind { drawPath(bentukMap(size, takik, 24.dp.toPx(), 14.dp.toPx()), Warna.biru) },
    ) {
        Row {
            Text(
                judul,
                style = MaterialTheme.typography.titleMedium,
                color = Warna.ink,
                modifier = Modifier.weight(1f).padding(start = 20.dp, top = 20.dp, end = 12.dp),
            )
            Box(Modifier.onSizeChanged { takik = it }.padding(start = 8.dp, bottom = 8.dp)) { sudut() }
        }
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp), content = isi)
    }
}

/** Rounded rectangle minus [takik] at the top right; [r] rounds the card, [t] rounds the notch. */
private fun bentukMap(ukuran: Size, takik: IntSize, r: Float, t: Float) = Path().apply {
    val kiriTakik = ukuran.width - takik.width
    val dasarTakik = takik.height.toFloat()
    moveTo(r, 0f)
    lineTo(kiriTakik - t, 0f)
    quadraticTo(kiriTakik, 0f, kiriTakik, t)
    lineTo(kiriTakik, dasarTakik - t)
    quadraticTo(kiriTakik, dasarTakik, kiriTakik + t, dasarTakik)
    lineTo(ukuran.width - r, dasarTakik)
    quadraticTo(ukuran.width, dasarTakik, ukuran.width, dasarTakik + r)
    lineTo(ukuran.width, ukuran.height - r)
    quadraticTo(ukuran.width, ukuran.height, ukuran.width - r, ukuran.height)
    lineTo(r, ukuran.height)
    quadraticTo(0f, ukuran.height, 0f, ukuran.height - r)
    lineTo(0f, r)
    quadraticTo(0f, 0f, r, 0f)
    close()
}

/** The mascot in the mood of a load band. Decorative: the band word is always written next to it. */
@Composable
fun MaskotBeban(kategori: KategoriBeban, modifier: Modifier = Modifier) {
    val pose = when (kategori) {
        KategoriBeban.RINGAN -> R.drawable.maskot_santai
        KategoriBeban.PADAT -> R.drawable.maskot_baca
        KategoriBeban.OVERLOAD -> R.drawable.maskot_lelah
    }
    // Crossfade follows the system animator scale: with animations removed the pose just switches.
    Crossfade(pose, modifier, label = "maskot") {
        Image(painterResource(it), contentDescription = null, modifier = Modifier.fillMaxSize())
    }
}

/** Filled score bar on the blue card. */
@Composable
private fun BilahSkor(skor: Int) {
    Box(Modifier.fillMaxWidth().height(12.dp).clip(Bentuk.pil).background(Warna.biruMuda)) {
        Box(
            Modifier
                .fillMaxWidth(skor.coerceIn(0, 100) / 100f)
                .fillMaxHeight()
                .clip(Bentuk.pil)
                .background(Warna.primary),
        )
    }
}

/** Week score with its band, one line of context, and the mascot; goes inside [KartuMap]. */
@Composable
fun RingkasanSkor(skor: Int, keterangan: String) {
    val kategori = kategori(skor)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row {
                Text(
                    "$skor",
                    style = MaterialTheme.typography.displayLarge,
                    color = Warna.ink,
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    " dari 100",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onBiruMuted,
                    modifier = Modifier.alignByBaseline(),
                )
            }
            ChipBeban(skor, kategori)
            Text(keterangan, style = MaterialTheme.typography.bodyMedium, color = Warna.onBiruMuted)
        }
        Spacer(Modifier.width(12.dp))
        MaskotBeban(kategori, Modifier.size(132.dp))
    }
    Spacer(Modifier.height(16.dp))
    BilahSkor(skor)
}

// Status

fun KategoriBeban.ikon(): ImageVector = when (this) {
    KategoriBeban.RINGAN -> Ikon.Aman
    KategoriBeban.PADAT -> Ikon.Segitiga
    KategoriBeban.OVERLOAD -> Ikon.Seru
}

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
fun ChipBeban(skor: Int, kategori: KategoriBeban, modifier: Modifier = Modifier, tampilkanKata: Boolean = true) {
    val warna = kategori.warna()
    Row(
        modifier.clip(Bentuk.pil).background(warna.wadah).padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(kategori.ikon(), contentDescription = null, tint = warna.aksen, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            if (tampilkanKata) "$skor ${kategori.label}" else "$skor",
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
        modifier.clip(Bentuk.pil).background(Warna.ai).padding(horizontal = 8.dp, vertical = 2.dp),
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

/** "AI sedang menyusun" skeleton, instead of a bare spinner. */
@Composable
fun KerangkaAi(teks: String = "AI sedang menyusun…", baris: Int = 3) {
    val denyut by rememberInfiniteTransition(label = "kerangka").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "denyut",
    )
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

// Event block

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

/** Segmented control: white track, dark blue active pill. */
@Composable
fun <T> KontrolSegmen(
    pilihan: List<Pair<T, String>>,
    terpilih: T,
    onPilih: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.clip(Bentuk.pil).background(Warna.surface).border(1.dp, Warna.outline, Bentuk.pil).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        pilihan.forEach { (nilai, teks) ->
            val aktif = nilai == terpilih
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(Bentuk.pil)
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

/** Selectable pill chip used for categories, days, and time slots (chip-slot). */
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
            .clip(Bentuk.pil)
            .background(if (terpilih) Warna.primaryContainer else Warna.surface)
            .border(1.dp, if (terpilih) Warna.primary else Warna.outline, Bentuk.pil)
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

/** Outlined text field colors shared by every form. */
@Composable
fun warnaInput() = OutlinedTextFieldDefaults.colors(
    unfocusedBorderColor = Warna.outlineStrong,
    focusedBorderColor = Warna.primary,
    unfocusedContainerColor = Warna.surface,
    focusedContainerColor = Warna.surface,
)
