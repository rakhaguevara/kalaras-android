package com.example.smartcalendar.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.ui.komponen.Laras
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Palet
import com.example.smartcalendar.ui.theme.Warna
import kotlinx.coroutines.launch

/** [latar] picks the flat color behind the picture, from the theme in use. */
private data class Halaman(
    val judul: String,
    val isi: String,
    @DrawableRes val gambar: Int,
    val latar: Palet.() -> Color,
)

private val HALAMAN = listOf(
    Halaman("Halo, aku Laras", "Aku bantu kamu mengatur kuliah, organisasi, kerja, dan tugas.",
        R.drawable.laras_onboarding_1) { langit },
    Halaman("Semua jadwalmu di satu tempat", "Satu kalender untuk semua kegiatan, lengkap dengan tenggatnya.",
        R.drawable.laras_onboarding_2) { tahapAkanDatang },
    Halaman("Istirahat ikut dihitung", "Jam tidur dan jeda antarkegiatan masuk ke hitungan bebanmu.",
        R.drawable.laras_onboarding_3) { tahapBerjalan },
    Halaman("Cek dulu sebelum bilang iya", "Lihat apakah kegiatan baru bentrok dengan jadwalmu.",
        R.drawable.laras_onboarding_4) { tahapSelesai },
    Halaman("Diingatkan sebelum tenggat", "Tugas yang belum punya waktu pengerjaan akan aku ingatkan.",
        R.drawable.laras_onboarding_5) { catatanTempel.first().first },
    Halaman("Siap mulai?", "Geser jadwal sebelum semuanya menumpuk.", R.drawable.laras_onboarding_6) { langit },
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

/** The picture fills the top of the page, up to the status bar; the text scrolls with it when it is large. */
@Composable
private fun IsiHalaman(halaman: Halaman) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val tinggiGambar = maxHeight * 0.62f
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(tinggiGambar)
                    .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                    .background(halaman.latar(Warna))
                    .statusBarsPadding()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Laras(halaman.gambar, Modifier.fillMaxSize())
            }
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
