package com.example.smartcalendar.ui.beranda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.kemajuanPersen
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.tenggatTeks
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.Instant
import java.time.ZoneId

/** Up to four sticky notes, two per row. */
@Composable
internal fun CatatanTempel(catatan: List<CatatanTugas>, zona: ZoneId, sekarang: Instant, onBuka: (String) -> Unit) {
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        catatan.withIndex().chunked(2).forEach { baris ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                baris.forEach { (urutan, isi) ->
                    LembarCatatan(isi, urutan, zona, sekarang, Modifier.weight(1f)) { onBuka(isi.tugas.id) }
                }
                if (baris.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LembarCatatan(
    catatan: CatatanTugas,
    urutan: Int,
    zona: ZoneId,
    sekarang: Instant,
    modifier: Modifier,
    onBuka: () -> Unit,
) {
    val (kertas, selotip) = Warna.catatanTempel[urutan % Warna.catatanTempel.size]
    val tugas = catatan.tugas
    Column(
        modifier
            .rotate(if (urutan % 2 == 0) -2f else 1.6f)
            .pitaSelotip(selotip)
            .clip(Bentuk.md)
            .background(kertas)
            .clickable(role = Role.Button, onClick = onBuka)
            .heightIn(min = 128.dp)
            .padding(start = 13.dp, end = 13.dp, top = 20.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            tugas.prioritas.label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.clip(Bentuk.sm).background(Warna.surface).padding(horizontal = 8.dp, vertical = 2.dp),
        )
        Text(
            tugas.judul,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            tugas.tenggatTeks(zona, sekarang) + "\n" +
                if (catatan.terjadwal) "${tugas.kemajuanPersen}% selesai" else "Belum dijadwalkan",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun Modifier.pitaSelotip(warna: Color): Modifier = drawWithContent {
    drawContent()
    val ukuran = Size(56.dp.toPx(), 16.dp.toPx())
    rotate(-3f, pivot = Offset(size.width / 2, 0f)) {
        drawRect(warna.copy(alpha = 0.85f), Offset((size.width - ukuran.width) / 2, -8.dp.toPx()), ukuran)
    }
}
