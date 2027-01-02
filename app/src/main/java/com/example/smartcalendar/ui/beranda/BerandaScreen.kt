package com.example.smartcalendar.ui.beranda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.RuangBilah
import com.example.smartcalendar.ui.TampilkanPesan
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.LingkaranOrang
import com.example.smartcalendar.ui.komponen.PanggungLaras
import com.example.smartcalendar.ui.komponen.gambar
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.PilihanCheckin
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.LocalDate
import java.time.ZoneId
import org.koin.compose.viewmodel.koinViewModel

/** Where Beranda can send the user. */
internal data class ArahBeranda(
    val kalender: (LocalDate) -> Unit,
    val beban: () -> Unit,
    /** Null opens the task list without picking a task. */
    val tugas: (String?) -> Unit,
    val grup: (String) -> Unit,
    val tambahKegiatan: () -> Unit,
)

@Composable
internal fun BerandaRoute(arah: ArahBeranda, tampilkanPesan: TampilkanPesan) {
    val vm: BerandaViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    KumpulkanEfek(vm.efek) { efek ->
        when (efek) {
            is BerandaEfek.Dipindah -> tampilkanPesan(efek.pesan) { vm.onEvent(BerandaEvent.Urungkan) }
        }
    }
    BerandaScreen(state, vm::onEvent, arah)
}

@Composable
internal fun BerandaScreen(ui: BerandaUiState, onEvent: (BerandaEvent) -> Unit, arah: ArahBeranda) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        KepalaBeranda(ui, onEvent)
        Column(Modifier.padding(horizontal = 16.dp)) {
            JudulBagian(ui.dipilih.panjang(), "Buka kalender") { arah.kalender(ui.dipilih) }
            JadwalHari(ui, arah)
            if (ui.catatan.isNotEmpty()) {
                JudulBagian("Tugas terdekat", "Semua tugas") { arah.tugas(null) }
                CatatanTempel(ui.catatan, ui.zona, ui.sekarang, ui.petTampil, onBuka = { arah.tugas(it) })
            }
            if (ui.undangan.isNotEmpty()) {
                JudulBagian("Menunggu jawabanmu")
                ui.undangan.forEach { BarisUndangan(it, ui.zona) { arah.grup(it.grupId) } }
            }
            JudulBagian("Seberapa berat harimu?")
            CheckinHarian(ui, onEvent)
            RuangBilah()
        }
    }
    if (ui.alasanPetTerbuka) PanelPet(ui, onTutup = { onEvent(BerandaEvent.TutupAlasanPet) }, onBeban = arah.beban)
}

@Composable
private fun JudulBagian(judul: String, aksi: String? = null, onAksi: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(judul, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
        if (aksi != null) TombolTeks(aksi, onAksi)
    }
}

@Composable
private fun JadwalHari(ui: BerandaUiState, arah: ArahBeranda) {
    if (ui.acara.isEmpty()) {
        Text("Tidak ada kegiatan di hari ini.", style = MaterialTheme.typography.bodyLarge)
        if (!ui.pet.adaJadwal) {
            TombolUtama("Tambah kegiatan", arah.tambahKegiatan, Modifier.fillMaxWidth().padding(top = 12.dp))
        }
        return
    }
    PenggarisHari(ui.acara, ui.celah, ui.dipilih, ui.zona) { acara ->
        if (acara.tugasId != null) arah.tugas(acara.tugasId) else arah.kalender(ui.dipilih)
    }
}

@Composable
private fun BarisUndangan(undangan: UndanganGrup, zona: ZoneId, onBuka: () -> Unit) {
    val ajakan = undangan.ajakan
    HorizontalDivider(color = Warna.outline)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onBuka)
            .heightIn(min = 60.dp)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LingkaranOrang(undangan.inisial)
        Column(Modifier.weight(1f)) {
            Text(ajakan.judul, style = MaterialTheme.typography.titleMedium)
            Text(
                "Dari ${ajakan.pengirim}, ${ajakan.waktu.mulai.tanggal(zona).panjang()}",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }
        Icon(Ikon.Kanan, contentDescription = null, tint = Warna.outlineStrong, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun CheckinHarian(ui: BerandaUiState, onEvent: (BerandaEvent) -> Unit) {
    PilihanCheckin(ui.balasan?.jawaban, onPilih = { onEvent(BerandaEvent.Checkin(it)) })
    val balasan = ui.balasan ?: return
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(Bentuk.lg)
            .background(Warna.langit)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(balasanTeks(balasan.besok, balasan.peringatan), style = MaterialTheme.typography.titleMedium)
        if (balasan.perluDukungan) {
            Text(
                "Tiga hari ini terasa berat. Kurangi satu hal kalau bisa, dan cerita ke orang terdekatmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onLangitMuted,
            )
        }
        if (balasan.saran != null && !ui.saranDilewati) {
            Text(saranTeks(balasan.saran, ui.zona), style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolUtama("Pindahkan", { onEvent(BerandaEvent.TerimaSaran) })
                TombolTeks("Lewati", { onEvent(BerandaEvent.LewatiSaran) }, warna = Warna.onPrimaryContainer)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PanelPet(ui: BerandaUiState, onTutup: () -> Unit, onBeban: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onTutup,
        containerColor = Warna.surface,
        shape = Bentuk.lembar,
        dragHandle = { Pegangan() },
    ) {
        Column(
            Modifier.padding(horizontal = 20.dp).padding(bottom = 20.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PanggungLaras(ui.pet.suasana.gambar(), Modifier.fillMaxWidth().height(210.dp).clip(Bentuk.lg))
            Text("Laras ${ui.pet.suasana.label}", style = MaterialTheme.typography.headlineMedium)
            Text(ui.alasanPet(), style = MaterialTheme.typography.bodyLarge)
            TombolUtama(
                "Lihat di Beban",
                {
                    onTutup()
                    onBeban()
                },
                Modifier.fillMaxWidth(),
            )
        }
    }
}
