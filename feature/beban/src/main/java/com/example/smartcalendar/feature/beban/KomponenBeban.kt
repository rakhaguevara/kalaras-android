package com.example.smartcalendar.feature.beban

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.core.ui.theme.warna
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.kategori
import java.util.Locale

@Composable
internal fun KartuBeban(
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Warna.surface,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            content()
        }
    }
}

@Composable
internal fun ChipStatus(
    skor: Int,
    kategori: KategoriBeban,
) {
    val warna = kategori.warna()

    Text(
        text = when (kategori) {
            KategoriBeban.RINGAN -> "$skor Ringan"
            KategoriBeban.PADAT -> "$skor Padat"
            KategoriBeban.OVERLOAD -> "$skor Overload"
        },
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(warna.wadah)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        color = warna.teks,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
internal fun BarisInfo(
    judul: String,
    isi: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            judul,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )

        Text(
            isi,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
        )
    }
}

internal fun formatJam(jam: Double): String {
    return String.format(Locale.US, "%.1f", jam)
}
