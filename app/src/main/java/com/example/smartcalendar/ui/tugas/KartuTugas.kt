package com.example.smartcalendar.ui.tugas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.TahapTugas
import com.example.smartcalendar.engine.Tugas
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.engine.kemajuanPersen
import com.example.smartcalendar.engine.tahap
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KartuMap
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.Laras
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.tenggatTeks
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna

private val TahapTugas.label: String
    get() = when (this) {
        TahapTugas.SELESAI -> "Selesai"
        TahapTugas.BERJALAN -> "Berjalan"
        TahapTugas.AKAN_DATANG -> "Akan datang"
    }

private val TahapTugas.warna: Color
    @Composable
    @ReadOnlyComposable
    get() = when (this) {
        TahapTugas.SELESAI -> Warna.tahapSelesai
        TahapTugas.BERJALAN -> Warna.tahapBerjalan
        TahapTugas.AKAN_DATANG -> Warna.tahapAkanDatang
    }

/** Work blocks of the chosen day with their hours on the left. */
@Composable
internal fun GarisWaktu(state: TugasUiState, onEvent: (TugasEvent) -> Unit, onPecah: (String) -> Unit) {
    if (state.blok.isEmpty()) {
        val tuntas = state.menunggu.isEmpty() && state.selesai.isNotEmpty()
        val gambar = when {
            !state.adaTugas -> R.drawable.laras_kosong
            tuntas -> R.drawable.laras_pesta
            else -> R.drawable.laras_lega
        }
        Laras(gambar, Modifier.fillMaxWidth().height(170.dp).padding(top = 12.dp))
        Text(
            if (state.adaTugas) "Belum ada waktu mengerjakan tugas di hari ini." else "Belum ada tugas.",
            style = MaterialTheme.typography.bodyLarge,
            color = Warna.onSurfaceMuted,
            modifier = Modifier.padding(vertical = 24.dp),
        )
        if (!state.adaTugas) {
            TombolUtama("Tambah tugas", { onEvent(TugasEvent.BukaForm()) }, Modifier.fillMaxWidth())
        }
        return
    }
    state.blok.forEachIndexed { urutan, blok ->
        if (urutan > 0) HorizontalDivider(color = Warna.outline)
        Row(
            Modifier.padding(vertical = 16.dp).height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RelJam(blok.acara.mulai.jamTeks(state.zona), blok.acara.selesai.jamTeks(state.zona))
            KartuTugas(blok, state, onEvent, onPecah, Modifier.weight(1f))
        }
    }
}

@Composable
private fun RelJam(mulai: String, selesai: String) {
    val warnaGaris = Warna.outlineStrong
    Column(Modifier.widthIn(min = 46.dp).width(IntrinsicSize.Max).fillMaxHeight().padding(top = 10.dp)) {
        Text(mulai, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        Box(
            Modifier.weight(1f).heightIn(min = 40.dp).width(40.dp).drawBehind {
                drawLine(
                    warnaGaris,
                    Offset(size.width / 2, 6.dp.toPx()),
                    Offset(size.width / 2, size.height - 6.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
                )
            },
        )
        Text(selesai, style = MaterialTheme.typography.labelLarge, color = Warna.onSurfaceMuted)
    }
}

@Composable
private fun KartuTugas(
    blok: BlokTugas,
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit,
    onPecah: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tugas = blok.tugas
    val terbuka = state.terbuka == tugas.id
    KartuMap(
        judul = tugas.tahap.label,
        modifier = modifier,
        warna = tugas.tahap.warna,
        sudut = {
            Text("${tugas.kemajuanPersen}%", style = MaterialTheme.typography.headlineMedium, color = Warna.ink)
        },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(Bentuk.md)
                .clickable(role = Role.Button) { onEvent(TugasEvent.BukaKartu(tugas.id)) }
                .semantics { stateDescription = if (terbuka) "Terbuka" else "Tertutup" },
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(tugas.judul, style = MaterialTheme.typography.titleLarge)
                tugas.mataKuliah?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                Text(tugas.tenggatTeks(state.zona, state.sekarang), style = MaterialTheme.typography.bodyMedium)
            }
            PanahBuka(terbuka)
        }
        if (blok.terlewat) {
            TandaPeringatan("Terlewat", Modifier.padding(top = 10.dp))
            if (tugas.deadline.isAfter(state.sekarang)) {
                TombolTeks("Cari waktu baru", { onEvent(TugasEvent.BukaCari(tugas.id)) }, warna = Warna.ink)
            }
        }
        AnimatedVisibility(terbuka) { IsiTugas(tugas, onEvent, onPecah) }
    }
}

@Composable
private fun PanahBuka(terbuka: Boolean) {
    val putaran by animateFloatAsState(if (terbuka) 180f else 0f, label = "panah kartu")
    Icon(Ikon.Bawah, contentDescription = null, modifier = Modifier.size(22.dp).rotate(putaran))
}

@Composable
private fun TandaPeringatan(teks: String, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(Bentuk.xs).background(Warna.cautionContainer).padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Ikon.Segitiga, contentDescription = null, tint = Warna.caution, modifier = Modifier.size(16.dp))
        Text(teks, style = MaterialTheme.typography.labelMedium, color = Warna.onCautionContainer)
    }
}

/** Steps to tick and the actions on the task; shared by timeline cards and unscheduled cards. */
@Composable
private fun IsiTugas(tugas: Tugas, onEvent: (TugasEvent) -> Unit, onPecah: (String) -> Unit) {
    Column(Modifier.padding(top = 10.dp)) {
        if (tugas.langkah.isEmpty()) {
            BarisCentang("Tandai selesai", tugas.status == StatusTugas.SELESAI) {
                onEvent(TugasEvent.TandaiSelesai(tugas.id, it))
            }
        }
        tugas.langkah.forEach { langkah ->
            BarisCentang(langkah.judul, langkah.selesai) {
                onEvent(TugasEvent.Centang(tugas.id, langkah.id))
            }
        }
        HorizontalDivider(color = Warna.ink.copy(alpha = 0.15f))
        Row {
            TombolTeks("Ubah", { onEvent(TugasEvent.BukaForm(tugas.id)) }, warna = Warna.ink)
            if (tugas.status == StatusTugas.BELUM) {
                TombolTeks("Pecah dengan AI", { onPecah(tugas.id) }, warna = Warna.ink)
            }
            TombolTeks("Hapus", { onEvent(TugasEvent.Hapus(tugas.id)) }, warna = Warna.ink)
        }
    }
}

@Composable
private fun BarisCentang(teks: String, selesai: Boolean, onUbah: (Boolean) -> Unit) {
    HorizontalDivider(color = Warna.ink.copy(alpha = 0.15f))
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(selesai, role = Role.Checkbox, onValueChange = onUbah),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            selesai,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = Warna.ink,
                uncheckedColor = Warna.ink,
                checkmarkColor = Warna.onInk,
            ),
        )
        Text(
            teks,
            style = MaterialTheme.typography.bodyLarge,
            textDecoration = if (selesai) TextDecoration.LineThrough else null,
        )
    }
}

/** Tasks without work time ahead; the engine looks for it only when asked. */
@Composable
internal fun BelumDijadwalkan(state: TugasUiState, onEvent: (TugasEvent) -> Unit, onPecah: (String) -> Unit) {
    if (state.menunggu.isEmpty()) return
    Text(
        "Belum dijadwalkan",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 16.dp, bottom = 12.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.menunggu.forEach { KartuMenunggu(it, state, onEvent, onPecah) }
    }
}

@Composable
private fun KartuMenunggu(
    menunggu: TugasMenunggu,
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit,
    onPecah: (String) -> Unit,
) {
    val tugas = menunggu.tugas
    val terbuka = state.terbuka == tugas.id
    val lewatTenggat = !tugas.deadline.isAfter(state.sekarang)
    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(Bentuk.sm)
                    .clickable(role = Role.Button) { onEvent(TugasEvent.BukaKartu(tugas.id)) }
                    .semantics { stateDescription = if (terbuka) "Terbuka" else "Tertutup" },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tugas.judul, style = MaterialTheme.typography.titleMedium)
                    Text(
                        listOfNotNull(
                            tugas.mataKuliah,
                            perkiraanTeks(tugas),
                            tugas.tenggatTeks(state.zona, state.sekarang),
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Warna.onSurfaceMuted,
                    )
                }
                PanahBuka(terbuka)
            }
            if (menunggu.terlewat && !lewatTenggat) TandaPeringatan("Terlewat", Modifier.padding(top = 10.dp))
            AnimatedVisibility(terbuka) { IsiTugas(tugas, onEvent, onPecah) }
            val lebar = Modifier.fillMaxWidth().padding(top = 14.dp)
            // Past the deadline there is no room left to search in, only the deadline to change.
            if (lewatTenggat) {
                TombolSekunder("Ubah tenggat", { onEvent(TugasEvent.BukaForm(tugas.id)) }, lebar)
            } else {
                TombolSekunder(
                    "Carikan waktu kosong",
                    { onEvent(TugasEvent.BukaCari(tugas.id)) },
                    lebar,
                    ikon = Ikon.CariWaktu,
                )
            }
        }
    }
}

private fun perkiraanTeks(tugas: Tugas): String? {
    val min = tugas.estimasiJamMin ?: return null
    val maks = tugas.estimasiJamMaks ?: min
    return if (min == maks) "perkiraan ${angkaJam(min)} jam" else "perkiraan ${angkaJam(min)}–${angkaJam(maks)} jam"
}
