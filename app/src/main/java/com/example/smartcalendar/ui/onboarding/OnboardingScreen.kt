package com.example.smartcalendar.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.SuasanaPet
import com.example.smartcalendar.ui.komponen.PanggungKapibara
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import kotlinx.coroutines.launch

private data class Halaman(val judul: String, val isi: String, val suasana: SuasanaPet)

private val HALAMAN = listOf(
    Halaman(
        judul = "Semua jadwalmu di satu tempat",
        isi = "Kuliah, organisasi, kerja, dan tugas terlihat dalam satu kalender.",
        suasana = SuasanaPet.SEGAR,
    ),
    Halaman(
        judul = "Cek dulu sebelum bilang iya",
        isi = "Lihat apakah kegiatan baru bentrok dengan jadwalmu.",
        suasana = SuasanaPet.BIASA,
    ),
    Halaman(
        judul = "Tahu kapan minggumu penuh",
        isi = "Geser jadwal sebelum semuanya menumpuk.",
        suasana = SuasanaPet.MENGANTUK,
    ),
)

@Composable
fun OnboardingScreen(onSelesai: () -> Unit) {
    val pager = rememberPagerState { HALAMAN.size }
    val scope = rememberCoroutineScope()
    val terakhir = pager.currentPage == HALAMAN.lastIndex

    fun keHalaman(indeks: Int) {
        scope.launch { pager.animateScrollToPage(indeks) }
    }

    BackHandler(enabled = pager.currentPage > 0) { keHalaman(pager.currentPage - 1) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Warna.background)
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Konten halaman
        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { indeks ->
            IsiHalaman(HALAMAN[indeks])
        }

        // Penanda halaman
        PenandaHalaman(aktif = pager.currentPage, jumlah = HALAMAN.size)

        // Tombol
        TombolUtama(
            teks = if (terakhir) "Mulai" else "Lanjut",
            onClick = { if (terakhir) onSelesai() else keHalaman(pager.currentPage + 1) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 24.dp),
        )
        TombolTeks("Lewati", onClick = onSelesai)
    }
}

/** The land fills the top of the page, up to the status bar; the text scrolls with it when it is large. */
@Composable
private fun IsiHalaman(halaman: Halaman) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val tinggiLanskap = maxHeight * 0.64f
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PanggungKapibara(halaman.suasana, Modifier.fillMaxWidth().height(tinggiLanskap), lebar = 190.dp)
            Text(
                halaman.judul,
                style = MaterialTheme.typography.headlineLarge,
                color = Warna.ink,
                modifier = Modifier.padding(horizontal = 24.dp).padding(top = 12.dp),
            )
            Text(
                halaman.isi,
                style = MaterialTheme.typography.bodyLarge,
                color = Warna.onSurfaceMuted,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun PenandaHalaman(aktif: Int, jumlah: Int) {
    Row(
        Modifier.clearAndSetSemantics { contentDescription = "Halaman ${aktif + 1} dari $jumlah" },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(jumlah) { indeks ->
            Box(
                Modifier
                    .size(width = if (indeks == aktif) 24.dp else 8.dp, height = 8.dp)
                    .clip(Bentuk.sm)
                    .background(if (indeks == aktif) Warna.primary else Warna.outlineStrong),
            )
        }
    }
}
