package com.example.smartcalendar.ui.grup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.data.Ajakan
import com.example.smartcalendar.data.JawabanAjakan
import com.example.smartcalendar.engine.Rentang
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.KepalaLembar
import com.example.smartcalendar.ui.komponen.Laras
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.Pengatur
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.durasiTeks
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.komponen.warnaInput
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import java.time.ZoneId

private const val JUDUL_MAKS = 60

@Composable
internal fun DaftarAjakan(ui: GrupUiState, onEvent: (GrupEvent) -> Unit) {
    Text(
        "Ajakan",
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 28.dp, bottom = 12.dp),
    )
    if (ui.ajakan.isEmpty()) {
        Text("Belum ada ajakan di grup ini.", style = MaterialTheme.typography.bodyLarge)
        return
    }
    val jumlahOrang = ui.grup?.jumlahOrang ?: return
    ui.ajakan.forEach { IsiAjakan(it, jumlahOrang, ui.zona, onEvent) }
}

/** [namaGrup] is written only outside the page of the group. */
@Composable
internal fun IsiAjakan(
    kartu: KartuAjakan,
    jumlahOrang: Int,
    zona: ZoneId,
    onEvent: (GrupEvent) -> Unit,
    namaGrup: String? = null,
) {
    val ajakan = kartu.ajakan
    HorizontalDivider(thickness = 2.dp, color = Warna.ink)
    Column(Modifier.padding(top = 14.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(ajakan.judul, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            TandaStatus(ajakan.mencariWaktu)
        }
        Column {
            Text(ajakan.waktu.teks(zona), style = MaterialTheme.typography.bodyLarge)
            Text(
                listOfNotNull(ajakan.pengirim?.let { "Dari $it" } ?: "Ajakanmu", namaGrup).joinToString(", "),
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }
        Kursi(ajakan, jumlahOrang)
        if (ajakan.bisa >= jumlahOrang) Laras(R.drawable.laras_terharu, Modifier.fillMaxWidth().height(130.dp))
        kartu.bentrokDengan?.let {
            KakiStatus(StatusPadat, Ikon.Segitiga, "Bertabrakan dengan $it. Hanya kamu yang melihat ini.")
        }
        AksiAjakan(ajakan, onEvent)
    }
}

private fun Rentang.teks(zona: ZoneId) = "${mulai.tanggal(zona).panjang()}, ${rentangJam(mulai, selesai, zona)}"

@Composable
private fun TandaStatus(mencariWaktu: Boolean) {
    val (latar, teks) = if (mencariWaktu) {
        Warna.cautionContainer to Warna.onCautionContainer
    } else {
        Warna.primaryContainer to Warna.onPrimaryContainer
    }
    Text(
        if (mencariWaktu) "Mencari waktu" else "Menunggu jawaban",
        style = MaterialTheme.typography.labelMedium,
        color = teks,
        modifier = Modifier.clip(Bentuk.xs).background(latar).padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** One seat per person; the counts below say the same in words, without naming anyone. */
@Composable
private fun Kursi(ajakan: Ajakan, jumlahOrang: Int) {
    val belum = (jumlahOrang - ajakan.bisa - ajakan.bentrok).coerceAtLeast(0)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(jumlahOrang) { urutan ->
                val warna = when {
                    urutan < ajakan.bisa -> Warna.safe
                    urutan < ajakan.bisa + ajakan.bentrok -> Warna.alert
                    else -> Warna.outline
                }
                Box(Modifier.weight(1f).height(12.dp).background(warna))
            }
        }
        Text(
            "${ajakan.bisa} bisa, ${ajakan.bentrok} bentrok, $belum belum menjawab",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun AksiAjakan(ajakan: Ajakan, onEvent: (GrupEvent) -> Unit) {
    val jawaban = ajakan.jawabanku
    when {
        ajakan.pengirim == null -> if (ajakan.mencariWaktu) {
            TombolUtama(
                "Pilih waktu baru",
                { onEvent(GrupEvent.CariWaktuBaru(ajakan.id)) },
                Modifier.fillMaxWidth(),
            )
        }

        jawaban == null -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TombolSekunder(
                "Bentrok",
                { onEvent(GrupEvent.Jawab(ajakan.id, JawabanAjakan.BENTROK)) },
                Modifier.weight(1f).heightIn(min = 48.dp),
            )
            TombolUtama("Bisa", { onEvent(GrupEvent.Jawab(ajakan.id, JawabanAjakan.BISA)) }, Modifier.weight(1f))
        }

        else -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Kamu menjawab ${if (jawaban == JawabanAjakan.BISA) "bisa" else "bentrok"}.",
                style = MaterialTheme.typography.bodyLarge,
            )
            TombolTeks("Ubah", { onEvent(GrupEvent.UbahJawaban(ajakan.id)) })
        }
    }
}

// Sheets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Lembar(judul: String, onTutup: () -> Unit, isi: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Warna.surface,
        shape = Bentuk.lembar,
        dragHandle = { Pegangan() },
    ) {
        KepalaLembar(judul, onTutup)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            content = isi,
        )
    }
}

@Composable
private fun Galat(teks: String?) {
    if (teks == null) return
    Text(
        teks,
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.alert,
        modifier = Modifier.padding(vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** "Ajak grup" with the time of the pressed band already filled in. */
@Composable
internal fun LembarAjakan(form: FormAjakan, zona: ZoneId, onEvent: (GrupEvent) -> Unit) {
    Lembar("Ajak grup", { onEvent(GrupEvent.TutupLembar) }) {
        Text(
            "${form.kosong.mulai.tanggal(zona).panjang()}, " +
                "kosong ${rentangJam(form.kosong.mulai, form.kosong.selesai, zona)}",
            style = MaterialTheme.typography.bodyLarge,
        )
        IsianAjakan(form, zona, onEvent)
        TombolUtama("Kirim ajakan", { onEvent(GrupEvent.KirimAjakan) }, Modifier.fillMaxWidth().padding(top = 12.dp))
    }
}

/** Name, start, and length; shared by the sheet and the "Acara bareng" page. */
@Composable
internal fun IsianAjakan(form: FormAjakan, zona: ZoneId, onEvent: (GrupEvent) -> Unit) {
    val papanKetik = LocalSoftwareKeyboardController.current
    Column {
        OutlinedTextField(
            form.judul,
            { onEvent(GrupEvent.UbahJudul(it.take(JUDUL_MAKS))) },
            label = { Text("Nama kegiatan") },
            singleLine = true,
            shape = Bentuk.md,
            colors = warnaInput(),
            keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { papanKetik?.hide() }),
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        )
        Pengatur(
            "Mulai",
            form.mulai.jamTeks(zona),
            null,
            onKurang = { onEvent(GrupEvent.GeserMulai(-1)) },
            onTambah = { onEvent(GrupEvent.GeserMulai(1)) },
        )
        HorizontalDivider(color = Warna.outline)
        Pengatur(
            "Lama",
            durasiTeks(form.jam),
            null,
            onKurang = { onEvent(GrupEvent.GeserLama(-1)) },
            onTambah = { onEvent(GrupEvent.GeserLama(1)) },
        )
        Galat(form.galat)
    }
}

@Composable
internal fun LembarPilihWaktu(isian: PilihWaktu, zona: ZoneId, onEvent: (GrupEvent) -> Unit) {
    Lembar(if (isian.punyaku) "Pilih waktu baru" else "Kapan kamu kosong?", { onEvent(GrupEvent.TutupLembar) }) {
        Text(
            when {
                isian.pilihan.isEmpty() && isian.punyaku -> "Belum ada waktu yang cocok minggu ini."
                isian.pilihan.isEmpty() -> "Tidak ada hari kosong di jam yang sama selama dua minggu."
                isian.punyaku -> "Semua yang berbagi kosong di waktu ini."
                else -> "Diambil dari kalendermu. ${isian.ajakan.pengirim} tidak melihat jadwalmu."
            },
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        isian.pilihan.forEach { waktu ->
            BarisWaktu(waktu, waktu in isian.terpilih, zona, satuSaja = isian.punyaku) {
                onEvent(GrupEvent.PilihWaktuLain(waktu))
            }
        }
        Galat(isian.galat)
        val tombol = when {
            isian.pilihan.isEmpty() && isian.punyaku -> return@Lembar
            isian.pilihan.isEmpty() -> "Jawab bentrok"
            isian.punyaku -> "Minta persetujuan lagi"
            else -> "Kirim waktu kosong"
        }
        TombolUtama(tombol, { onEvent(GrupEvent.KirimWaktu) }, Modifier.fillMaxWidth().padding(top = 12.dp))
    }
}

@Composable
private fun BarisWaktu(waktu: Rentang, terpilih: Boolean, zona: ZoneId, satuSaja: Boolean, onPilih: () -> Unit) {
    HorizontalDivider(color = Warna.outline)
    Row(
        Modifier
            .fillMaxWidth()
            .then(
                if (satuSaja) {
                    Modifier.selectable(terpilih, role = Role.RadioButton, onClick = onPilih)
                } else {
                    Modifier.toggleable(terpilih, role = Role.Checkbox) { onPilih() }
                },
            )
            .heightIn(min = 60.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (satuSaja) RadioButton(terpilih, onClick = null) else Checkbox(terpilih, onCheckedChange = null)
        Column {
            Text(waktu.mulai.tanggal(zona).panjang(), style = MaterialTheme.typography.titleMedium)
            Text(
                rentangJam(waktu.mulai, waktu.selesai, zona),
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }
    }
}
