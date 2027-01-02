package com.example.smartcalendar.ui.profil

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.RuangBilah
import com.example.smartcalendar.ui.TampilkanPesan
import com.example.smartcalendar.ui.komponen.BatasLanskap
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.Lanskap
import com.example.smartcalendar.ui.komponen.Pemandangan
import com.example.smartcalendar.ui.komponen.Pengatur
import com.example.smartcalendar.ui.komponen.PenghuniLanskap
import com.example.smartcalendar.ui.komponen.TombolNotifikasi
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.terasHari
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ProfilRoute(tampilkanPesan: TampilkanPesan) {
    val vm: ProfilViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    KumpulkanEfek(vm.efek) { efek ->
        when (efek) {
            is ProfilEfek.Pesan -> tampilkanPesan(
                efek.teks,
                if (efek.bisaUrung) ({ vm.onEvent(ProfilEvent.Urungkan) }) else null,
            )
        }
    }
    ProfilScreen(state, vm::onEvent)
}

/** Scale of the week's hours, as on the home screen. */
private const val JAM_PENUH = 12.5

/** Every setting on one page; a row opens its panel from the bottom, never a new page. */
@Composable
internal fun ProfilScreen(state: ProfilUiState, onEvent: (ProfilEvent) -> Unit) {
    val buka: (Panel) -> Unit = { onEvent(ProfilEvent.BukaPanel(it)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        KepalaProfil(state, buka)
        Column(Modifier.padding(horizontal = 16.dp)) {
            JudulBagian("Kapasitas saya")
            DaftarKapasitas(state.profil, onEvent)
            JudulBagian("Pengaturan")
            BarisPanel(Ikon.Tema, Panel.TEMA, state.sesi.tema.label, buka)
            BarisPanel(Ikon.Lonceng, Panel.PENGINGAT, if (state.sesi.pengingatAktif) "Aktif" else "Mati", buka)
            BarisPanel(Ikon.Pet, Panel.PET, if (state.sesi.petTampil) "Tampil" else "Disembunyikan", buka)
            BarisPanel(Ikon.Contoh, Panel.CONTOH, state.persona.nama, buka)
            BarisPanel(Ikon.Info, Panel.SKOR, null, buka)
            BarisPanel(Ikon.Data, Panel.DATA, null, buka)
            BarisPanel(Ikon.Profil, Panel.AKUN, null, buka, terakhir = true)
            RuangBilah()
        }
    }
    state.panel?.let { PanelProfil(it, state, onEvent) }
}

/** The name on this week's land; the limit moves with every press on the capacity. */
@Composable
private fun KepalaProfil(state: ProfilUiState, onBuka: (Panel) -> Unit) {
    val kapasitas = state.profil.kapasitasJam
    Lanskap(
        Pemandangan.PAPUA,
        teras = state.harian.map { hari ->
            val lewat = hari.tanggal in state.hariLewat
            terasHari(
                hari.tanggal,
                hari.totalJam,
                if (lewat) KategoriBeban.OVERLOAD else KategoriBeban.RINGAN,
                "${angkaJam(hari.totalJam)} jam" + if (lewat) ", melewati batas" else "",
            )
        },
        dipilih = state.harian.indexOfFirst { it.tanggal == state.hariIni },
        batas = BatasLanskap(kapasitas, "Batas ${angkaJam(kapasitas)} jam"),
        maksimum = maxOf(JAM_PENUH, kapasitas + 1, state.harian.maxOf { it.totalJam }),
        tinggi = 178.dp,
        penghuni = if (state.sesi.petTampil) {
            PenghuniLanskap(state.pet.suasana, "Laras ${state.pet.suasana.label}. Atur Laras") {
                onBuka(Panel.PET)
            }
        } else {
            null
        },
    ) {
        Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp).padding(top = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    state.nama,
                    style = MaterialTheme.typography.displayMedium,
                    color = Warna.ink,
                    modifier = Modifier.weight(1f),
                )
                TombolNotifikasi(Modifier.offset(x = 12.dp))
            }
            if (state.sesi.prodi.isNotBlank()) {
                Text(state.sesi.prodi, style = MaterialTheme.typography.bodyLarge, color = Warna.onLangitMuted)
            }
            Text(
                if (state.hariLewat.isEmpty()) {
                    "Tidak ada hari yang melewati batasmu minggu ini."
                } else {
                    "${state.hariLewat.size} hari melewati batasmu minggu ini."
                },
                style = MaterialTheme.typography.titleMedium,
                color = Warna.ink,
                modifier = Modifier.padding(top = 4.dp),
            )
            TombolTeks(
                "Ubah profil",
                { onBuka(Panel.IDENTITAS) },
                // Takes back the padding of the button, so its text lines up with the name.
                Modifier.offset(x = (-12).dp),
                warna = Warna.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun JudulBagian(teks: String) {
    Text(
        teks,
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 28.dp, bottom = 8.dp),
    )
}

@Composable
private fun DaftarKapasitas(profil: ProfilKapasitas, onEvent: (ProfilEvent) -> Unit) {
    fun geser(pengaturan: Pengaturan, arah: Int) = onEvent(ProfilEvent.Geser(pengaturan, arah))
    Pengatur(
        "Jam aktif per hari",
        "${angkaJam(profil.kapasitasJam)} jam",
        "Batas satu hari",
        onKurang = { geser(Pengaturan.KAPASITAS, -1) },
        onTambah = { geser(Pengaturan.KAPASITAS, 1) },
    )
    HorizontalDivider(color = Warna.outline)
    Pengatur(
        "Jeda kegiatan",
        "${profil.jedaMin.toMinutes()} mnt",
        null,
        onKurang = { geser(Pengaturan.JEDA, -1) },
        onTambah = { geser(Pengaturan.JEDA, 1) },
    )
    HorizontalDivider(color = Warna.outline)
    Pengatur(
        "Waktu tempuh",
        "${profil.transit.toMinutes()} mnt",
        "Ditambah bila lokasinya berbeda",
        onKurang = { geser(Pengaturan.TRANSIT, -1) },
        onTambah = { geser(Pengaturan.TRANSIT, 1) },
    )
    HorizontalDivider(color = Warna.outline)
    Pengatur(
        "Tidur minimum",
        "${angkaJam(profil.tidurMin.toMinutes() / 60.0)} jam",
        null,
        onKurang = { geser(Pengaturan.TIDUR, -1) },
        onTambah = { geser(Pengaturan.TIDUR, 1) },
    )
}

@Composable
private fun BarisPanel(
    ikon: ImageVector,
    panel: Panel,
    nilai: String?,
    onBuka: (Panel) -> Unit,
    terakhir: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(Bentuk.sm)
            .clickable(role = Role.Button) { onBuka(panel) }
            .heightIn(min = 54.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(ikon, contentDescription = null, tint = Warna.primary, modifier = Modifier.size(20.dp))
        Text(panel.judul, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (nilai != null) Text(nilai, style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted)
        Icon(Ikon.Kanan, contentDescription = null, tint = Warna.outlineStrong, modifier = Modifier.size(18.dp))
    }
    if (!terakhir) HorizontalDivider(color = Warna.outline)
}
