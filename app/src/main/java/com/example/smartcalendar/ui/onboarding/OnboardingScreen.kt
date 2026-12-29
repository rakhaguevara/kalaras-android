package com.example.smartcalendar.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import kotlinx.coroutines.launch

/** One onboarding page. Swap [ikon] for your own illustration in [Ilustrasi]. */
private data class Halaman(val judul: String, val isi: String, val ikon: ImageVector)

// Template text and icons: replace with the final design.
private val HALAMAN = listOf(
    Halaman(
        judul = "Semua jadwalmu di satu tempat",
        isi = "Kuliah, organisasi, kerja, dan tugas terlihat dalam satu kalender.",
        ikon = Ikon.Kalender,
    ),
    Halaman(
        judul = "Cek dulu sebelum bilang iya",
        isi = "Lihat apakah kegiatan baru bentrok dengan jadwalmu.",
        ikon = Ikon.Tugas,
    ),
    Halaman(
        judul = "Tahu kapan minggumu penuh",
        isi = "Geser jadwal sebelum semuanya menumpuk.",
        ikon = Ikon.Beban,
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
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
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
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        )
        TombolTeks("Lewati", onClick = onSelesai)
    }
}

@Composable
private fun IsiHalaman(halaman: Halaman) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Ilustrasi(halaman.ikon)
        Text(
            halaman.judul,
            style = MaterialTheme.typography.headlineLarge,
            color = Warna.ink,
            textAlign = TextAlign.Center,
        )
        Text(
            halaman.isi,
            style = MaterialTheme.typography.bodyLarge,
            color = Warna.onSurfaceMuted,
            textAlign = TextAlign.Center,
        )
    }
}

/** Placeholder for the artwork of a page. */
@Composable
private fun Ilustrasi(ikon: ImageVector) {
    Box(
        Modifier.padding(bottom = 12.dp).size(200.dp).clip(Bentuk.lg).background(Warna.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(ikon, contentDescription = null, tint = Warna.onPrimaryContainer, modifier = Modifier.size(72.dp))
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
                    .clip(Bentuk.pil)
                    .background(if (indeks == aktif) Warna.primary else Warna.outlineStrong),
            )
        }
    }
}
