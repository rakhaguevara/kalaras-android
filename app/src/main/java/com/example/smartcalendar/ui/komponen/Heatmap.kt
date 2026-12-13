package com.example.smartcalendar.ui.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.GayaAngka
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import java.time.LocalDate

data class SelHeatmap(val tanggal: LocalDate, val nilai: Int) {
    val kategori: KategoriBeban get() = kategori(nilai)
}

/**
 * Seven daily cells: value, short band word, status color, and hatching on Overload so the band
 * never depends on color alone. [sorot] outlines days worth pointing at (e.g. days a draft touches).
 */
@Composable
fun JalurHeatmap(
    sel: List<SelHeatmap>,
    modifier: Modifier = Modifier,
    dipilih: LocalDate? = null,
    sorot: Set<LocalDate> = emptySet(),
    tinggi: Dp = 84.dp,
    ringkas: Boolean = false,
    onPilih: ((LocalDate) -> Unit)? = null,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        sel.forEach { s ->
            val w = s.kategori.warna()
            val tepi = when {
                s.tanggal == dipilih -> Warna.primary
                s.tanggal in sorot -> Warna.onSurface
                else -> null
            }
            Column(
                Modifier
                    .weight(1f)
                    .heightIn(min = tinggi)
                    .clip(Bentuk.md)
                    .background(w.wadah)
                    .then(if (s.kategori == KategoriBeban.OVERLOAD) Modifier.arsir(w.aksen.copy(alpha = 0.22f)) else Modifier)
                    .then(if (tepi != null) Modifier.border(2.dp, tepi, Bentuk.md) else Modifier)
                    .then(if (onPilih != null) Modifier.clickable(role = Role.Button) { onPilih(s.tanggal) } else Modifier)
                    .semantics { contentDescription = "${s.tanggal.panjang()}, ${s.nilai} ${s.kategori.label}" }
                    .padding(vertical = 8.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(s.tanggal.hariSingkat(), style = MaterialTheme.typography.labelSmall, color = w.teks)
                Spacer(Modifier.height(2.dp))
                Text(
                    "${s.nilai}",
                    style = if (ringkas) MaterialTheme.typography.titleMedium else GayaAngka.copy(fontSize = MaterialTheme.typography.headlineMedium.fontSize),
                    color = w.teks,
                )
                if (!ringkas) {
                    Spacer(Modifier.height(2.dp))
                    Icon(s.kategori.ikon(), contentDescription = null, tint = w.aksen, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

/** Key under a heatmap; wraps on narrow screens. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KeteranganHeatmap(modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        KategoriBeban.entries.forEach { k ->
            val w = k.warna()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(k.ikon(), contentDescription = null, tint = w.aksen, modifier = Modifier.size(14.dp))
                Spacer(Modifier.size(4.dp))
                val rentang = when (k) {
                    KategoriBeban.RINGAN -> "di bawah 50"
                    KategoriBeban.PADAT -> "50–74"
                    KategoriBeban.OVERLOAD -> "75+"
                }
                Text("${k.label} $rentang", style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
            }
        }
    }
}
