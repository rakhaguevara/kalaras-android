package com.example.smartcalendar.ui.kalender

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.BlokAcara
import com.example.smartcalendar.ui.komponen.ChipBeban
import com.example.smartcalendar.ui.komponen.HARI_SINGKAT
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.KartuRingkasan
import com.example.smartcalendar.ui.komponen.KontrolSegmen
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.TombolLembut
import com.example.smartcalendar.ui.komponen.NadaLembut
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.angkaJam
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.ikon
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.rentangMinggu
import com.example.smartcalendar.ui.komponen.sapaan
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusBentrok
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun KalenderScreen(
    onCekDraf: (String) -> Unit,
    vm: KalenderViewModel = koinViewModel(),
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var detail by remember { mutableStateOf<Acara?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 16.dp).padding(top = 8.dp)) {
                Text(
                    "${sapaan(ui.sekarang, ui.zona)}, ${ui.persona.nama}",
                    style = MaterialTheme.typography.headlineLarge,
                )
                Spacer(Modifier.height(4.dp))
                Text(ui.ringkasMinggu(), style = MaterialTheme.typography.bodyLarge, color = Warna.onSurfaceMuted)
            }
        }
        item { DeretRingkasan(ui) }
        item {
            KontrolSegmen(
                pilihan = listOf(Tampilan.HARI to "Hari", Tampilan.MINGGU to "Minggu"),
                terpilih = ui.pilihan.tampilan,
                onPilih = vm::ubahTampilan,
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            )
        }
        item { NavigasiMinggu(ui, onGeser = vm::geserMinggu, onHariIni = vm::keHariIni) }
        item { TabFilter(ui, vm::ubahFilter) }

        when (ui.pilihan.tampilan) {
            Tampilan.HARI -> {
                item { JalurHari(ui, vm::pilihTanggal) }
                val tgl = ui.pilihan.dipilih
                item {
                    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(tgl.panjang(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        ui.analisis.hari(tgl)?.let { ChipBeban(it.skor, it.kategori) }
                    }
                }
                val daftar = ui.kejadianPada(tgl)
                if (daftar.isEmpty()) {
                    item { KosongHari(ui) }
                } else {
                    val garisSekarang = if (tgl == ui.hariIni) daftar.indexOfFirst { it.mulai.isAfter(ui.sekarang) } else -2
                    daftar.forEachIndexed { i, a ->
                        if (i == garisSekarang) item(key = "sekarang") { GarisSekarang(ui.sekarang.jamTeks(ui.zona)) }
                        item(key = a.id) {
                            BlokAcara(
                                a, ui.zona,
                                bentrok = ui.bentrokPer.containsKey(a.id),
                                onClick = { detail = a },
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                    if (garisSekarang == -1) item(key = "sekarang") { GarisSekarang(ui.sekarang.jamTeks(ui.zona)) }
                }
            }
            Tampilan.MINGGU -> {
                (0L..6L).map { ui.awal.plusDays(it) }.forEach { tgl ->
                    item(key = "kepala-$tgl") {
                        Row(
                            Modifier.padding(horizontal = 16.dp).padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                tgl.panjang() + if (tgl == ui.hariIni) " · hari ini" else "",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            ui.analisis.hari(tgl)?.let { ChipBeban(it.skor, it.kategori) }
                        }
                    }
                    val daftar = ui.kejadianPada(tgl)
                    if (daftar.isEmpty()) {
                        item(key = "kosong-$tgl") {
                            Text(
                                "Tidak ada kegiatan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Warna.onSurfaceMuted,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                    items(daftar, key = { it.id }) { a ->
                        BlokAcara(
                            a, ui.zona,
                            bentrok = ui.bentrokPer.containsKey(a.id),
                            onClick = { detail = a },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
    }

    detail?.let { kejadian ->
        SheetDetail(
            kejadian = kejadian,
            induk = vm.acaraInduk(kejadian.id),
            bentrok = ui.bentrokPer[kejadian.id].orEmpty(),
            zona = ui.zona,
            onTutup = { detail = null },
            onCekDraf = { detail = null; onCekDraf(it) },
            onSimpanDraf = { vm.aktifkanDraf(it); detail = null },
            onHapus = { vm.hapus(it); detail = null },
        )
    }
}

@Composable
private fun DeretRingkasan(ui: KalenderUi) {
    val skorKategori = kategori(ui.analisis.skor)
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            KartuRingkasan(
                Warna.tintLavender, Warna.ai, Ikon.Beban,
                "${ui.analisis.skor}", "dari 100",
                "Skor minggu ini · ${skorKategori.label}",
            )
        }
        item {
            KartuRingkasan(
                Warna.tintAmber, Warna.caution, Ikon.Segitiga,
                "${ui.hariPadat}", "hari",
                "Padat atau lebih, skor 50 ke atas",
            )
        }
        item {
            KartuRingkasan(
                Warna.tintPeach, Warna.nowLine, Ikon.Seru,
                "${ui.jumlahBentrok}", "bentrok",
                if (ui.jumlahBentrok == 0) "Tidak ada yang perlu dibereskan" else "Perlu dibereskan minggu ini",
            )
        }
        item {
            KartuRingkasan(
                Warna.tintSky, Warna.primary, Ikon.Tugas,
                "${ui.tugasDekat.size}", "deadline",
                "Dalam 7 hari ke depan",
            )
        }
        item {
            KartuRingkasan(
                Warna.tintMint, Warna.safe, Ikon.Jam,
                angkaJam(ui.jamKosong), "jam",
                "Sisa kapasitas minggu ini",
            )
        }
    }
}

@Composable
private fun NavigasiMinggu(ui: KalenderUi, onGeser: (Int) -> Unit, onHariIni: () -> Unit) {
    Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onGeser(-1) }) { Icon(Ikon.Kiri, contentDescription = "Minggu sebelumnya") }
        Text(
            rentangMinggu(ui.awal),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { onGeser(1) }) { Icon(Ikon.Kanan, contentDescription = "Minggu berikutnya") }
        TombolTeks("Hari ini", onHariIni)
    }
}

@Composable
private fun TabFilter(ui: KalenderUi, onPilih: (Filter) -> Unit) {
    val tab = listOf(
        Filter.SEMUA to "Semua",
        Filter.BENTROK to "Bentrok (${ui.bentrokPer.size})",
        Filter.DRAF to "Draf (${ui.jumlahDraf})",
    )
    Column {
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
        ) {
            tab.forEach { (f, teks) ->
                val aktif = ui.pilihan.filter == f
                Column(
                    Modifier
                        .heightIn(min = 44.dp)
                        .clip(Bentuk.sm)
                        .clickable(role = Role.Tab) { onPilih(f) }
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        teks,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (aktif) Warna.primary else Warna.onSurfaceMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier.width(48.dp).height(2.dp)
                            .background(if (aktif) Warna.primary else androidx.compose.ui.graphics.Color.Transparent),
                    )
                }
            }
        }
        HorizontalDivider(color = Warna.outline)
    }
}

/** Seven date circles with a small load marker under each (day-circle-selected). */
@Composable
private fun JalurHari(ui: KalenderUi, onPilih: (LocalDate) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        (0L..6L).map { ui.awal.plusDays(it) }.forEach { tgl ->
            val dipilih = tgl == ui.pilihan.dipilih
            val hariIni = tgl == ui.hariIni
            val rincian = ui.analisis.hari(tgl)
            Column(
                Modifier
                    .weight(1f)
                    .clip(Bentuk.md)
                    .clickable(role = Role.Tab) { onPilih(tgl) }
                    .padding(vertical = 6.dp)
                    .semantics {
                        contentDescription = buildString {
                            append(tgl.panjang())
                            rincian?.let { append(", skor ${it.skor} ${it.kategori.label}") }
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(tgl.hariSingkat(), style = MaterialTheme.typography.labelSmall, color = Warna.onSurfaceMuted)
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (dipilih) Warna.primary else Warna.surface)
                        .then(if (hariIni && !dipilih) Modifier.border(1.5.dp, Warna.primary, CircleShape) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${tgl.dayOfMonth}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (dipilih) Warna.onPrimary else Warna.onSurface,
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (rincian != null) PenandaBeban(rincian)
            }
        }
    }
}

@Composable
private fun PenandaBeban(r: RincianSkor) {
    val w = r.kategori.warna()
    Row(
        Modifier.clip(Bentuk.pil).background(w.wadah).padding(horizontal = 5.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(r.kategori.ikon(), contentDescription = null, tint = w.aksen, modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(2.dp))
        Text("${r.skor}", style = MaterialTheme.typography.labelSmall, color = w.teks)
    }
}

@Composable
private fun GarisSekarang(jam: String) {
    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            jam,
            style = MaterialTheme.typography.labelSmall,
            color = Warna.onNowLine,
            modifier = Modifier.clip(Bentuk.pil).background(Warna.nowLine).padding(horizontal = 8.dp, vertical = 2.dp),
        )
        Box(Modifier.weight(1f).height(1.dp).background(Warna.nowLine))
    }
}

@Composable
private fun KosongHari(ui: KalenderUi) {
    val teks = when (ui.pilihan.filter) {
        Filter.SEMUA -> if (ui.kejadian.isEmpty()) {
            "Belum ada kegiatan minggu ini. Tambah dari kalimat biasa, misalnya: rapat divisi Rabu jam 7 malam."
        } else {
            "Tidak ada kegiatan di hari ini."
        }
        Filter.BENTROK -> "Tidak ada bentrok di hari ini."
        Filter.DRAF -> "Tidak ada draf di hari ini."
    }
    Text(
        teks,
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.onSurfaceMuted,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetDetail(
    kejadian: Acara,
    induk: Acara?,
    bentrok: List<Bentrok>,
    zona: ZoneId,
    onTutup: () -> Unit,
    onCekDraf: (String) -> Unit,
    onSimpanDraf: (String) -> Unit,
    onHapus: (String) -> Unit,
) {
    val idInduk = kejadian.idInduk
    val draf = kejadian.status == StatusAcara.DRAF
    val berulang = induk?.aturanUlang != null
    var konfirmasiHapus by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Warna.surface,
        shape = Bentuk.xl.copy(bottomStart = androidx.compose.foundation.shape.CornerSize(0), bottomEnd = androidx.compose.foundation.shape.CornerSize(0)),
        dragHandle = { Pegangan() },
    ) {
        Column(
            Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(kejadian.judul, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                if (draf) {
                    Text(
                        "Draf",
                        style = MaterialTheme.typography.labelSmall,
                        color = Warna.onSurfaceMuted,
                        modifier = Modifier.clip(Bentuk.pil).background(Warna.surfaceAlt).padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            BarisInfo(Ikon.Kalender, "${kejadian.mulai.atZone(zona).toLocalDate().panjang()} · ${rentangJam(kejadian.mulai, kejadian.selesai, zona)}")
            induk?.aturanUlang?.let { u ->
                BarisInfo(Ikon.Jam, "Setiap " + u.hari.sorted().joinToString(", ") { HARI_SINGKAT.getValue(it) })
            }
            kejadian.lokasi?.let { BarisInfo(Ikon.Lokasi, it) }
            BarisInfo(Ikon.Tugas, kejadian.kategori.label)

            bentrok.forEach { b ->
                val keras = b is Bentrok.Keras
                KakiStatus(
                    status = if (keras) StatusBentrok else StatusPadat,
                    ikon = if (keras) Ikon.Seru else Ikon.Segitiga,
                    teks = teksBentrok(b, kejadian.id, zona),
                )
            }

            Spacer(Modifier.height(4.dp))
            if (draf) {
                TombolUtama("Cek dampaknya", { onCekDraf(idInduk) }, Modifier.fillMaxWidth())
                TombolLembut("Simpan ke kalender", { onSimpanDraf(idInduk) }, Modifier.fillMaxWidth(), nada = NadaLembut.MINT)
                TombolTeks("Hapus draf", { onHapus(idInduk) }, Modifier.fillMaxWidth(), warna = Warna.alert)
            } else {
                TombolSekunder(
                    if (berulang) "Hapus semua pertemuan" else "Hapus kegiatan",
                    { konfirmasiHapus = true },
                    Modifier.fillMaxWidth(),
                    ikon = Ikon.Hapus,
                )
            }
        }
    }

    if (konfirmasiHapus) {
        AlertDialog(
            onDismissRequest = { konfirmasiHapus = false },
            title = { Text("Hapus ${kejadian.judul}?") },
            text = {
                Text(
                    if (berulang) "Semua pertemuan mingguan kegiatan ini akan dihapus dari kalender."
                    else "Kegiatan ini akan dihapus dari kalender.",
                )
            },
            confirmButton = { TombolTeks("Hapus", { konfirmasiHapus = false; onHapus(idInduk) }, warna = Warna.alert) },
            dismissButton = { TombolTeks("Batal", { konfirmasiHapus = false }) },
            containerColor = Warna.surface,
        )
    }
}

@Composable
private fun BarisInfo(ikon: ImageVector, teks: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(ikon, contentDescription = null, tint = Warna.onSurfaceMuted, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(teks, style = MaterialTheme.typography.bodyMedium)
    }
}

internal fun teksBentrok(b: Bentrok, id: String, zona: ZoneId): String = when (b) {
    is Bentrok.Keras -> {
        val lain = if (b.a.id == id) b.b else b.a
        "Bertabrakan dengan ${lain.judul} (${rentangJam(lain.mulai, lain.selesai, zona)})."
    }
    is Bentrok.JedaKurang -> {
        val lain = if (b.sebelum.id == id) b.sesudah else b.sebelum
        "Jeda dengan ${lain.judul} hanya ${b.jeda.toMinutes()} menit, kurang dari ${b.minimum.toMinutes()} menit."
    }
    is Bentrok.IstirahatTerpotong ->
        "Waktu istirahat hanya ${angkaJam(b.jarak.toMinutes() / 60.0)} jam, kurang dari ${angkaJam(b.minimum.toMinutes() / 60.0)} jam."
}
