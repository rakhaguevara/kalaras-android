package com.example.smartcalendar.ui.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna

/** How many invitations wait for the user, and the way to them. */
data class Lonceng(val jumlah: Int, val onBuka: () -> Unit)

/** Set once by the shell, so no screen has to pass the bell along. */
val LocalLonceng = compositionLocalOf { Lonceng(0) {} }

/** The bell at the top right of every page. */
@Composable
fun TombolNotifikasi(modifier: Modifier = Modifier) {
    val lonceng = LocalLonceng.current
    Box(
        modifier
            .size(48.dp)
            .clip(Bentuk.md)
            .clickable(role = Role.Button, onClick = lonceng.onBuka)
            .semantics {
                contentDescription =
                    if (lonceng.jumlah == 0) "Notifikasi" else "Notifikasi, ${lonceng.jumlah} menunggu kamu"
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Ikon.Lonceng, contentDescription = null, tint = Warna.ink, modifier = Modifier.size(24.dp))
        if (lonceng.jumlah > 0) {
            Text(
                "${lonceng.jumlah}",
                style = MaterialTheme.typography.labelSmall,
                color = Warna.onPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-4).dp, y = 4.dp)
                    .clip(Bentuk.sm)
                    .background(Warna.alert)
                    .widthIn(min = 18.dp)
                    .padding(horizontal = 4.dp)
                    .clearAndSetSemantics { },
            )
        }
    }
}
