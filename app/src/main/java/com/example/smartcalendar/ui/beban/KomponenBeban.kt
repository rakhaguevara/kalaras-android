package com.example.smartcalendar.ui.beban

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.ui.theme.Warna

@Composable
internal fun JudulBeban(teks: String) {
    Text(
        teks,
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 32.dp, bottom = 12.dp),
    )
}

@Composable
internal fun BarisLabelNilai(judul: String, isi: String) {
    HorizontalDivider(color = Warna.outline)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(judul, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(isi, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.End)
    }
}
