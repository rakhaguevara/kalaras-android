
package com.example.smartcalendar.ui.kalender

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.ChipBeban
import com.example.smartcalendar.ui.komponen.HARI_SINGKAT
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.KontrolSegmen
import com.example.smartcalendar.ui.komponen.NadaLembut
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.TombolLembut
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
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusBentrok
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import org.koin.compose.viewmodel.koinViewModel
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun KalenderScreen(
    onCekDraf: (String) -> Unit,
    onAnalisis: () -> Unit,
    onTambahKegiatan: () -> Unit = {},
    onTempelWhatsApp: () -> Unit = {},
    onImportDokumen: (Array<String>) -> Unit,
    vm: KalenderViewModel = koinViewModel(),
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var detail by remember { mutableStateOf<Acara?>(null) }
    var tampilkanModalImpor by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HeaderKalender(
                minggu = rentangMinggu(ui.awal),
                ringkasan = ui.ringkasMinggu(),
            )
        }

        item {
            RingkasanMinggu(ui, onAnalisis)
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TombolUtama(
                    teks = "＋ Tambah kegiatan",
                    onClick = onTambahKegiatan,
                )

                TombolSekunder(
                    teks = "▢ Tempel WhatsApp",
                    onClick = onTempelWhatsApp,
                )

                TombolSekunder(
                    teks = "⇧ Import",
                    onClick = { tampilkanModalImpor = true },
                )

            }
        }

        item {
            KontrolSegmen(
                pilihan = listOf(
                    Tampilan.HARI to "Hari",
                    Tampilan.MINGGU to "Minggu",
                    Tampilan.BULAN to "Bulan",
                ),
                terpilih = ui.pilihan.tampilan,
                onPilih = vm::ubahTampilan,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
            )
        }

        item {
            TabFilter(ui, vm::ubahFilter)
        }

        if (ui.pilihan.tampilan != Tampilan.BULAN) {
            item {
                KartuPermukaan(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        NavigasiMinggu(
                            ui = ui,
                            onGeser = vm::geserMinggu,
                            onHariIni = vm::keHariIni,
                        )

                        if (ui.pilihan.tampilan == Tampilan.HARI) {
                            JalurHari(ui, vm::pilihTanggal)
                        }
                    }
                }
            }
        }

        when (ui.pilihan.tampilan) {
            Tampilan.HARI -> {
                val tanggal = ui.pilihan.dipilih
                val acaraHari = ui.kejadianPada(tanggal)

                item {
                    AgendaHari(
                        tanggal = tanggal,
                        rincian = ui.analisis.hari(tanggal),
                        acara = acaraHari,
                        zona = ui.zona,
                        sekarang = ui.sekarang,
                        hariIni = tanggal == ui.hariIni,
                        bentrokPer = ui.bentrokPer,
                        filter = ui.pilihan.filter,
                        kapasitasJam = ui.kapasitasJam,
                        tidakAdaAcaraMingguIni = ui.kejadian.isEmpty(),
                        onAcaraKlik = { detail = it },
                    )
                }
            }

            Tampilan.MINGGU -> {
                (0L..6L).forEach { offset ->
                    val tanggal = ui.awal.plusDays(offset)
                    val acaraHari = ui.kejadianPada(tanggal)

                    item(key = "agenda-$tanggal") {
                        KartuPermukaan(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            padding = 16.dp,
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        tanggal.panjang() +
                                                if (tanggal == ui.hariIni) " · Hari ini" else "",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )

                                    ui.analisis.hari(tanggal)?.let {
                                        ChipBeban(it.skor, it.kategori)
                                    }
                                }

                                if (acaraHari.isEmpty()) {
                                    Text(
                                        "Tidak ada kegiatan terjadwal",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Warna.onSurfaceMuted,
                                    )
                                } else {
                                    acaraHari.forEach { acara ->
                                        KartuAcaraMinggu(
                                            acara = acara,
                                            zona = ui.zona,
                                            bentrok = ui.bentrokPer.containsKey(acara.id),
                                            onClick = { detail = acara },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Tampilan.BULAN -> {
                val tanggal = ui.pilihan.dipilih

                item {
                    KalenderBulan(
                        tanggal = tanggal,
                        hariIni = ui.hariIni,
                        hariBerAcara = ui.hariBerAcara,
                        onPilihTanggal = vm::pilihTanggal,
                        onGeserBulan = vm::geserBulan,
                    )
                }

                item {
                    AgendaHari(
                        tanggal = tanggal,
                        rincian = ui.analisis.hari(tanggal),
                        acara = ui.kejadianPada(tanggal),
                        zona = ui.zona,
                        sekarang = ui.sekarang,
                        hariIni = tanggal == ui.hariIni,
                        bentrokPer = ui.bentrokPer,
                        filter = ui.pilihan.filter,
                        kapasitasJam = ui.kapasitasJam,
                        tidakAdaAcaraMingguIni = ui.kejadian.isEmpty(),
                        onAcaraKlik = { detail = it },
                    )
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
            onCekDraf = {
                detail = null
                onCekDraf(it)
            },
            onSimpanDraf = {
                vm.aktifkanDraf(it)
                detail = null
            },
            onHapus = {
                vm.hapus(it)
                detail = null
            },
            onUbah = {
                detail = null
                // Sambungkan ke alur edit acara saat rute edit tersedia.
            },
        )
    }
    if (tampilkanModalImpor) {
        ModalImporJadwal(
            onTutup = {
                tampilkanModalImpor = false
            },
            onPilihGambarKrs = {
                tampilkanModalImpor = false
                onImportDokumen(arrayOf("image/*"))
            },
            onPilihBerkasIcs = {
                tampilkanModalImpor = false
                onImportDokumen(arrayOf("text/calendar", "text/plain"))
            },
        )
    }
}


@Composable
private fun KartuAcaraMinggu(
    acara: Acara,
    zona: ZoneId,
    bentrok: Boolean,
    onClick: () -> Unit,
) {
    val warnaKategori = acara.kategori.warna()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Bentuk.lg)
            .background(Warna.surface)
            .border(
                width = if (bentrok) 1.5.dp else 1.dp,
                color = if (bentrok) Warna.caution else Warna.outline,
                shape = Bentuk.lg,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            acara.mulai.jamTeks(zona),
            modifier = Modifier
                .clip(Bentuk.md)
                .background(Warna.surfaceAlt)
                .padding(horizontal = 9.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Warna.ink,
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                acara.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = Warna.ink,
            )

            acara.lokasi?.let { lokasi ->
                Text(
                    labelLokasi(lokasi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                )
            }
        }

        Text(
            acara.kategori.label,
            modifier = Modifier
                .clip(CircleShape)
                .background(warnaKategori.isi)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = warnaKategori.garis,
        )

        Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = null,
            tint = Warna.onSurfaceMuted,
            modifier = Modifier.size(28.dp),
        )

    }
}

@Composable
private fun HeaderKalender(
    minggu: String,
    ringkasan: String,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            minggu,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
            color = Warna.ink,
        )

        Text(
            ringkasan,
            style = MaterialTheme.typography.bodyLarge,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun RingkasanMinggu(
    ui: KalenderUi,
    onAnalisis: () -> Unit,
) {
    val skorKategori = kategori(ui.analisis.skor)

    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        padding = 20.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Ringkasan beban pekan ini",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = Warna.onSurfaceMuted,
                )

                Text(
                    "Lihat analisis  ›",
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Warna.surface)
                        .border(1.dp, Warna.outline, CircleShape)
                        .clickable(role = Role.Button, onClick = onAnalisis)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Warna.onPrimaryContainer,
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    "${ui.analisis.skor}",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Warna.ink,
                )

                Text(
                    " /100",
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = Warna.onSurfaceMuted,
                )

                Spacer(Modifier.width(12.dp))
                ChipBeban(ui.analisis.skor, skorKategori)
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(Warna.surfaceAlt),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(
                            ui.analisis.skor.coerceIn(0, 100) / 100f,
                        )
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(Warna.primary),
                )
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "Hari padat: ${ui.hariPadat}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                )

                Text(
                    "Padat 50 · Overload 75",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetrikKalender(
                    judul = "Hari padat",
                    nilai = "${ui.hariPadat}",
                    unit = "hari",
                    modifier = Modifier.weight(1f),
                )

                MetrikKalender(
                    judul = "Bentrok",
                    nilai = "${ui.jumlahBentrok}",
                    unit = "kasus",
                    modifier = Modifier.weight(1f),
                )

                MetrikKalender(
                    judul = "Ruang kosong",
                    nilai = angkaJam(ui.jamKosong),
                    unit = "jam",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MetrikKalender(
    judul: String,
    nilai: String,
    unit: String,
    modifier: Modifier = Modifier,
) {
    KartuPermukaan(
        modifier = modifier,
        padding = 12.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                judul,
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )

            Row(
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    nilai,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                    color = Warna.ink,
                )

                Text(
                    " $unit",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun TabFilter(
    ui: KalenderUi,
    onPilih: (Filter) -> Unit,
) {
    val filter = listOf(
        Filter.SEMUA to "Semua",
        Filter.BENTROK to "Bentrok",
        Filter.PADAT to "Padat",
        Filter.DRAF to "Draf",
    )

    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filter.forEach { (nilai, labelFilter) ->
            val aktif = ui.pilihan.filter == nilai

            val jumlah = when (nilai) {
                Filter.SEMUA -> ui.kejadian.size
                Filter.BENTROK -> ui.kejadian.count {
                    it.id in ui.bentrokPer
                }
                Filter.PADAT -> ui.hariPadat
                Filter.DRAF -> ui.jumlahDraf
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (aktif) Warna.primaryContainer else Warna.surface,
                    )
                    .border(
                        width = 1.dp,
                        color = if (aktif) Warna.primary else Warna.outline,
                        shape = CircleShape,
                    )
                    .clickable(role = Role.Tab) {
                        onPilih(nilai)
                    }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    labelFilter,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (aktif) {
                        Warna.onPrimaryContainer
                    } else {
                        Warna.onSurfaceMuted
                    },
                )

                Text(
                    "$jumlah",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (aktif) {
                        Warna.primary
                    } else {
                        Warna.onSurfaceMuted
                    },
                )
            }
        }
    }
}

@Composable
private fun NavigasiMinggu(
    ui: KalenderUi,
    onGeser: (Int) -> Unit,
    onHariIni: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            ui.pilihan.dipilih.panjang(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )

        IconButton(onClick = { onGeser(-1) }) {
            Icon(
                Ikon.Kiri,
                contentDescription = "Minggu sebelumnya",
            )
        }

        IconButton(onClick = { onGeser(1) }) {
            Icon(
                Ikon.Kanan,
                contentDescription = "Minggu berikutnya",
            )
        }
    }

    Text(
        rentangMinggu(ui.awal),
        style = MaterialTheme.typography.bodySmall,
        color = Warna.onSurfaceMuted,
    )

    TombolTeks(
        teks = "Hari ini",
        onClick = onHariIni,
        modifier = Modifier.heightIn(min = 36.dp),
    )
}

@Composable
private fun JalurHari(
    ui: KalenderUi,
    onPilih: (LocalDate) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        (0L..6L).forEach { offset ->
            val tanggal = ui.awal.plusDays(offset)
            val dipilih = tanggal == ui.pilihan.dipilih
            val hariIni = tanggal == ui.hariIni
            val rincian = ui.analisis.hari(tanggal)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(Bentuk.md)
                    .clickable(role = Role.Tab) {
                        onPilih(tanggal)
                    }
                    .padding(vertical = 6.dp)
                    .semantics {
                        contentDescription = buildString {
                            append(tanggal.panjang())
                            rincian?.let {
                                append(", skor ${it.skor} ${it.kategori.label}")
                            }
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    tanggal.hariSingkat(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Warna.onSurfaceMuted,
                )

                Box(
                    Modifier
                        .padding(vertical = 5.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (dipilih) Warna.primary else Color.Transparent,
                        )
                        .then(
                            if (hariIni && !dipilih) {
                                Modifier.border(
                                    1.5.dp,
                                    Warna.primary,
                                    CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${tanggal.dayOfMonth}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (dipilih) {
                            Warna.onPrimary
                        } else {
                            Warna.onSurface
                        },
                    )
                }

                rincian?.let {
                    PenandaBeban(it)
                }
            }
        }
    }
}

@Composable
private fun KalenderBulan(
    tanggal: LocalDate,
    hariIni: LocalDate,
    hariBerAcara: Set<LocalDate>,
    onPilihTanggal: (LocalDate) -> Unit,
    onGeserBulan: (Int) -> Unit,
) {
    val bulan = tanggal.withDayOfMonth(1)

    val awalGrid = bulan.minusDays(
        (bulan.dayOfWeek.value - 1).toLong()
    )

    val hariTerakhir = bulan.withDayOfMonth(
        bulan.lengthOfMonth()
    )

    val akhirGrid = hariTerakhir.plusDays(
        (7 - hariTerakhir.dayOfWeek.value).toLong()
    )

    val semuaTanggal = generateSequence(awalGrid) { hari ->
        if (hari < akhirGrid) hari.plusDays(1) else null
    }.toList()

    val namaBulan = bulan.format(
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale("id", "ID")
        )
    ).replaceFirstChar {
        it.uppercase(Locale("id", "ID"))
    }

    val namaHari = listOf(
        "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
    )

    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        padding = 16.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    namaBulan,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Warna.ink,
                )

                Text(
                    "Pekan dimulai Senin",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                namaHari.forEach { nama ->
                    Text(
                        text = nama,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = Warna.onSurfaceMuted,
                    )
                }
            }

            semuaTanggal.chunked(7).forEachIndexed { indeksPekan, pekan ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp),
                ) {
                    pekan.forEach { hari ->
                        val bulanIni =
                            hari.month == bulan.month &&
                                    hari.year == bulan.year

                        val dipilih = hari == tanggal
                        val hariIniAktif = hari == hariIni
                        val adaAcara = hari in hariBerAcara

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(62.dp)
                                .clip(Bentuk.md)
                                .clickable(role = Role.Button) {
                                    onPilihTanggal(hari)
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(
                                        width = 40.dp,
                                        height = 42.dp,
                                    )
                                    .clip(Bentuk.md)
                                    .background(
                                        when {
                                            dipilih -> Warna.primary
                                            indeksPekan == 0 -> Warna.surface
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (hariIniAktif && !dipilih) {
                                            Modifier.border(
                                                1.dp,
                                                Warna.primary,
                                                Bentuk.md,
                                            )
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${hari.dayOfMonth}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (dipilih) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    color = when {
                                        dipilih -> Warna.onPrimary
                                        bulanIni -> Warna.onSurface
                                        else -> Warna.onSurfaceMuted.copy(
                                            alpha = 0.5f
                                        )
                                    },
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (adaAcara && bulanIni) {
                                            Warna.primary
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PenandaBeban(
    rincian: RincianSkor,
) {
    val status = rincian.kategori.warna()

    Row(
        Modifier
            .clip(Bentuk.pil)
            .background(status.wadah)
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = rincian.kategori.ikon(),
            contentDescription = null,
            tint = status.aksen,
            modifier = Modifier.size(11.dp),
        )

        Spacer(Modifier.width(3.dp))

        Text(
            "${rincian.skor}",
            style = MaterialTheme.typography.labelSmall,
            color = status.teks,
        )
    }
}

@Composable
private fun AgendaHari(
    tanggal: LocalDate,
    rincian: RincianSkor?,
    acara: List<Acara>,
    zona: ZoneId,
    sekarang: java.time.Instant,
    hariIni: Boolean,
    bentrokPer: Map<String, List<Bentrok>>,
    filter: Filter,
    kapasitasJam: Double,
    tidakAdaAcaraMingguIni: Boolean,
    onAcaraKlik: (Acara) -> Unit,
) {
    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        padding = 16.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                tanggal.panjang(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )

            if (rincian != null) {
                val kapasitasSisa =
                    (kapasitasJam - rincian.totalJam).coerceAtLeast(0.0)

                Text(
                    "Terisi ${angkaJam(rincian.totalJam)} jam · " +
                            "sisa ${angkaJam(kapasitasSisa)} jam dari " +
                            "${angkaJam(kapasitasJam)} jam",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Warna.onSurfaceMuted,
                )

                ChipBeban(rincian.skor, rincian.kategori)
            }

            if (acara.isNotEmpty()) {
                HorizontalDivider(color = Warna.outline)

                DaftarTimeline(
                    acara = acara,
                    zona = zona,
                    sekarang = sekarang,
                    hariIni = hariIni,
                    bentrokPer = bentrokPer,
                    tampilkanJeda = filter == Filter.SEMUA,
                    onAcaraKlik = onAcaraKlik,
                )
            } else {
                TeksKosong(
                    filter = filter,
                    tidakAdaAcaraMingguIni = tidakAdaAcaraMingguIni,
                )
            }
        }
    }
}

@Composable
private fun DaftarTimeline(
    acara: List<Acara>,
    zona: ZoneId,
    sekarang: java.time.Instant,
    hariIni: Boolean,
    bentrokPer: Map<String, List<Bentrok>>,
    tampilkanJeda: Boolean,
    onAcaraKlik: (Acara) -> Unit,
) {
    val berikutSekarang = acara.indexOfFirst {
        it.mulai.isAfter(sekarang)
    }

    acara.forEachIndexed { indeks, kegiatan ->
        if (hariIni && indeks == berikutSekarang) {
            GarisSekarang(jam = sekarang.jamTeks(zona))
        }

        BarisTimeline(
            acara = kegiatan,
            zona = zona,
            bentrok = bentrokPer.containsKey(kegiatan.id),
            onClick = { onAcaraKlik(kegiatan) },
        )

        val berikutnya = acara.getOrNull(indeks + 1)

        if (tampilkanJeda && berikutnya != null) {
            val jedaMenit = Duration.between(
                kegiatan.selesai,
                berikutnya.mulai,
            ).toMinutes()

            if (jedaMenit > 0) {
                val kurang = bentrokPer[kegiatan.id].orEmpty().any {
                    it is Bentrok.JedaKurang &&
                            it.sebelum.id == kegiatan.id &&
                            it.sesudah.id == berikutnya.id
                }

                TeksJeda(jedaMenit, kurang)
            }
        }
    }
}

@Composable
private fun BarisTimeline(
    acara: Acara,
    zona: ZoneId,
    bentrok: Boolean,
    onClick: () -> Unit,
) {
    val warnaKategori = acara.kategori.warna()

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            Modifier.width(58.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                acara.mulai.jamTeks(zona),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )

            Spacer(Modifier.height(32.dp))

            Text(
                acara.selesai.jamTeks(zona),
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
            )
        }

        KartuPermukaan(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (bentrok) {
                        Modifier.border(
                            1.5.dp,
                            Warna.alert,
                            Bentuk.lg,
                        )
                    } else {
                        Modifier
                    },
                )
                .clickable(onClick = onClick),
            padding = 14.dp,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        acara.judul,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Text(
                        acara.kategori.label,
                        modifier = Modifier
                            .clip(Bentuk.pil)
                            .background(warnaKategori.isi)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = warnaKategori.garis,
                    )
                }

                acara.lokasi?.let { lokasi ->
                    Text(
                        "⌖  ${labelLokasi(lokasi)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Warna.onSurfaceMuted,
                    )
                }

                if (bentrok) {
                    Text(
                        "⚠  Ada bentrok atau jeda yang perlu diperiksa",
                        modifier = Modifier
                            .clip(Bentuk.md)
                            .background(Warna.cautionContainer)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = Warna.onCautionContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun TeksJeda(
    menit: Long,
    kurang: Boolean,
) {
    val nilai = if (kurang) "kurang" else "cukup"

    val teks = if (menit >= 60) {
        val jam = menit / 60
        val sisaMenit = menit % 60

        if (sisaMenit == 0L) {
            "Jeda $jam jam · $nilai"
        } else {
            "Jeda $jam jam $sisaMenit mnt · $nilai"
        }
    } else {
        "Jeda $menit mnt · $nilai"
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 70.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "⋮",
            color = Warna.outlineStrong,
        )

        Spacer(Modifier.width(10.dp))

        Text(
            teks,
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun GarisSekarang(
    jam: String,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            jam,
            style = MaterialTheme.typography.labelSmall,
            color = Warna.onNowLine,
            modifier = Modifier
                .clip(Bentuk.pil)
                .background(Warna.nowLine)
                .padding(horizontal = 8.dp, vertical = 3.dp),
        )

        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(Warna.nowLine),
        )
    }
}

@Composable
private fun TeksKosong(
    filter: Filter,
    tidakAdaAcaraMingguIni: Boolean,
) {
    val teks = when (filter) {
        Filter.SEMUA -> {
            if (tidakAdaAcaraMingguIni) {
                "Belum ada kegiatan minggu ini. Tambahkan kegiatan untuk melihat jadwal harian."
            } else {
                "Tidak ada kegiatan di hari ini."
            }
        }

        Filter.BENTROK -> "Tidak ada bentrok di hari ini."
        Filter.PADAT -> "Tidak ada acara pada hari yang padat."
        Filter.DRAF -> "Tidak ada draf di hari ini."
    }

    Text(
        teks,
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.onSurfaceMuted,
    )
}

private fun labelLokasi(lokasi: String): String {
    return when (lokasi.trim().lowercase(Locale("id", "ID"))) {
        "sekre",
        "sekre himpunan",
        "sekretariat h mti",
        "sekretariat hmti" -> "Sekretariat HMTI"

        else -> lokasi
    }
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
    onUbah: () -> Unit,
) {
    val idInduk = kejadian.idInduk
    val draf = kejadian.status == StatusAcara.DRAF
    val berulang = induk?.aturanUlang != null

    var konfirmasiHapus by remember {
        mutableStateOf(false)
    }

    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        ),
        containerColor = Warna.surface,
        shape = Bentuk.xl.copy(
            bottomStart = androidx.compose.foundation.shape.CornerSize(0),
            bottomEnd = androidx.compose.foundation.shape.CornerSize(0),
        ),
        dragHandle = {
            Pegangan()
        },
    ) {
        Column(
            Modifier
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header kategori, judul, dan tombol tutup
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val warnaKategori = kejadian.kategori.warna()

                    Text(
                        kejadian.kategori.label,
                        modifier = Modifier
                            .clip(Bentuk.pil)
                            .background(warnaKategori.isi)
                            .padding(
                                horizontal = 12.dp,
                                vertical = 7.dp,
                            ),
                        style = MaterialTheme.typography.labelLarge,
                        color = warnaKategori.garis,
                    )

                    Spacer(Modifier.weight(1f))

                    IconButton(
                        onClick = onTutup,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Warna.surface)
                            .border(
                                1.dp,
                                Warna.outline,
                                CircleShape,
                            ),
                    ) {
                        Icon(
                            Ikon.Tutup,
                            contentDescription = "Tutup detail acara",
                            tint = Warna.onSurfaceMuted,
                        )
                    }
                }

                Text(
                    kejadian.judul,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Warna.ink,
                )
            }

            HorizontalDivider(color = Warna.outline)

            // Informasi tanggal dan waktu
            BarisInfo(
                Ikon.Kalender,
                "${kejadian.mulai.atZone(zona).toLocalDate().panjang()} · " +
                        rentangJam(
                            kejadian.mulai,
                            kejadian.selesai,
                            zona,
                        ),
            )

            kejadian.lokasi?.let { lokasi ->
                BarisInfo(
                    Ikon.Lokasi,
                    labelLokasi(lokasi),
                )
            }

            // Informasi bentrok kegiatan
            bentrok.forEach { masalah ->
                val keras = masalah is Bentrok.Keras

                KakiStatus(
                    status = if (keras) {
                        StatusBentrok
                    } else {
                        StatusPadat
                    },
                    ikon = if (keras) {
                        Ikon.Seru
                    } else {
                        Ikon.Segitiga
                    },
                    teks = teksBentrok(
                        masalah,
                        kejadian.id,
                        zona,
                    ),
                )
            }

            Spacer(Modifier.height(4.dp))

            if (draf) {
                // Tombol khusus kegiatan draf
                TombolLembut(
                    "Simpan ke kalender",
                    { onSimpanDraf(idInduk) },
                    Modifier.fillMaxWidth(),
                    nada = NadaLembut.MINT,
                )

                TombolTeks(
                    "Hapus draf",
                    { konfirmasiHapus = true },
                    Modifier.fillMaxWidth(),
                    warna = Warna.alert,
                )
            } else {
                // Tombol ubah dan hapus kegiatan aktif
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KartuPermukaan(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onUbah),
                        padding = 14.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "✎",
                                color = Warna.onSurfaceMuted,
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(
                                "Ubah acara",
                                color = Warna.ink,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(Bentuk.pil)
                            .background(Warna.alertContainer)
                            .clickable {
                                konfirmasiHapus = true
                            }
                            .padding(
                                horizontal = 14.dp,
                                vertical = 14.dp,
                            ),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Ikon.Hapus,
                            contentDescription = null,
                            tint = Warna.alert,
                            modifier = Modifier.size(18.dp),
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "Hapus",
                            color = Warna.alert,
                        )
                    }
                }
            }
        }
    }

    // Dialog konfirmasi penghapusan
    if (konfirmasiHapus) {
        AlertDialog(
            onDismissRequest = {
                konfirmasiHapus = false
            },
            title = {
                Text(
                    if (draf) {
                        "Hapus draf ${kejadian.judul}?"
                    } else {
                        "Hapus ${kejadian.judul}?"
                    }
                )
            },
            text = {
                Text(
                    when {
                        draf -> {
                            "Draf kegiatan ini akan dihapus dan tidak dapat dikembalikan."
                        }

                        berulang -> {
                            "Semua pertemuan mingguan kegiatan ini akan dihapus dari kalender."
                        }

                        else -> {
                            "Kegiatan ini akan dihapus dari kalender."
                        }
                    }
                )
            },
            confirmButton = {
                TombolTeks(
                    "Hapus",
                    {
                        konfirmasiHapus = false
                        onHapus(idInduk)
                    },
                    warna = Warna.alert,
                )
            },
            dismissButton = {
                TombolTeks(
                    "Batal",
                    {
                        konfirmasiHapus = false
                    },
                )
            },
            containerColor = Warna.surface,
        )
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModalImporJadwal(
    onTutup: () -> Unit,
    onPilihGambarKrs: () -> Unit,
    onPilihBerkasIcs: () -> Unit,
) {
    var tabGambar by remember { mutableStateOf(true) }
    var setujuKirim by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        ),
        containerColor = Warna.surface,
        shape = Bentuk.xl.copy(
            bottomStart = androidx.compose.foundation.shape.CornerSize(0),
            bottomEnd = androidx.compose.foundation.shape.CornerSize(0),
        ),
        dragHandle = {
            Pegangan()
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header modal

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Impor jadwal",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )

                Text(
                    "Pembacaan AI",
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Warna.primaryContainer)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Warna.onPrimaryContainer,
                )

                Spacer(Modifier.weight(1f))

                IconButton(onClick = onTutup) {
                    Icon(
                        Ikon.Tutup,
                        contentDescription = "Tutup impor jadwal",
                        tint = Warna.onSurfaceMuted,
                    )
                }
            }


            // Pilihan jenis berkas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(CircleShape)
                    .background(Warna.surfaceAlt)
                    .padding(4.dp),
            ) {
                listOf(
                    "Screenshot KRS",
                    "Berkas .ics",
                ).forEachIndexed { index, label ->
                    val aktif = tabGambar == (index == 0)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(
                                if (aktif) {
                                    Warna.surface
                                } else {
                                    Color.Transparent
                                },
                            )
                            .clickable {
                                tabGambar = index == 0
                            }
                            .padding(
                                horizontal = 8.dp,
                                vertical = 10.dp,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = Warna.ink,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            HorizontalDivider(color = Warna.outline)

            // Kartu pemilihan berkas
            KartuPermukaan(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                padding = 20.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = "Ikon unggah gambar",
                        tint = Warna.onSurfaceMuted,
                        modifier = Modifier.size(32.dp),
                    )

                    Text(
                        "Unggah tangkapan layar KRS kuliah",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        "AI mengekstrak mata kuliah, hari, jam, dan ruang. " +
                                "Periksa seluruh baris sebelum disimpan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Warna.onSurfaceMuted,
                        textAlign = TextAlign.Center,
                    )


                    // Tombol pemilihan berkas

                    Button(
                        onClick = {
                            if (setujuKirim) {
                                onPilihGambarKrs()
                            }
                        },
                        enabled = !tabGambar || setujuKirim,
                        shape = Bentuk.pil,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Warna.primary,
                            contentColor = Warna.onPrimary,
                            disabledContainerColor = Warna.primary.copy(alpha = 0.45f),
                            disabledContentColor = Warna.onPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("Pilih gambar KRS")
                    }
                }
            }

            // Persetujuan pengiriman gambar
            if (tabGambar) {
                KartuPermukaan(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    padding = 12.dp,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = setujuKirim,
                            onCheckedChange = {
                                setujuKirim = it
                            },
                        )

                        Text(
                            "Saya menyetujui gambar KRS dikirim ke layanan AI hanya untuk ekstraksi jadwal dan tidak disimpan di log server.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Warna.onSurfaceMuted,
                        )
                    }
                }
            }

            HorizontalDivider(color = Warna.outline)


// Tombol simpan dan tutup
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = Bentuk.pil,
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = Warna.primary.copy(alpha = 0.45f),
                        disabledContentColor = Warna.onPrimary,
                    ),
                ) {
                    Text("Simpan 0 acara dan hitung ulang")
                }

                TombolSekunder(
                    teks = "Tutup",
                    onClick = onTutup,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

        }
    }
}

@Composable
private fun BarisInfo(
    ikon: ImageVector,
    teks: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            ikon,
            contentDescription = null,
            tint = Warna.onSurfaceMuted,
            modifier = Modifier.size(20.dp),
        )

        Spacer(Modifier.width(10.dp))

        Text(
            teks,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

internal fun teksBentrok(
    bentrok: Bentrok,
    id: String,
    zona: ZoneId,
): String = when (bentrok) {
    is Bentrok.Keras -> {
        val lain = if (bentrok.a.id == id) {
            bentrok.b
        } else {
            bentrok.a
        }

        "Bertabrakan dengan ${lain.judul} " +
                "(${rentangJam(lain.mulai, lain.selesai, zona)})."
    }

    is Bentrok.JedaKurang -> {
        val lain = if (bentrok.sebelum.id == id) {
            bentrok.sesudah
        } else {
            bentrok.sebelum
        }

        "Jeda dengan ${lain.judul} hanya ${bentrok.jeda.toMinutes()} menit, " +
                "kurang dari ${bentrok.minimum.toMinutes()} menit."
    }

    is Bentrok.IstirahatTerpotong -> {
        "Waktu istirahat hanya " +
                "${angkaJam(bentrok.jarak.toMinutes() / 60.0)} jam, " +
                "kurang dari ${angkaJam(bentrok.minimum.toMinutes() / 60.0)} jam."
    }
}

@Preview(showBackground = true)
@Composable
private fun KalenderHeaderPreview() {
    MaterialTheme {
        Column(
            Modifier
                .background(Warna.background)
                .padding(16.dp),
        ) {
            HeaderKalender(
                minggu = "30 Nov – 6 Des 2026",
                ringkasan = "Jadwal Raka · 11 kegiatan pekan ini",
            )
        }
    }
}
