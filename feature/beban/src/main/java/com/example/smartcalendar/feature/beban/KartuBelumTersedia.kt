package com.example.smartcalendar.feature.beban

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.theme.Warna

@Composable
internal fun KartuProfilKomitmen() {
    KartuBeban {
        Text(
            "Profil komitmen organisasi",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            "Rentang jam bersifat perkiraan untuk membantu menyeimbangkan kegiatan.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )

        Text(
            "Data komitmen organisasi belum tersedia pada BebanViewModel.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
internal fun KartuPetaSemester() {
    KartuBeban {
        Text(
            "Peta beban semester",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            "Ringkasan beban selama satu semester",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Riwayat 16 minggu belum tersedia.",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )

        Text(
            "Untuk menampilkan peta semester seperti referensi desain, aplikasi perlu menyimpan dan menyediakan riwayat analisis beban setiap minggu.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
internal fun KartuReviewMingguan() {
    KartuBeban {
        Text(
            "Review mingguan",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            "Evaluasi rencana dan realisasi kegiatan",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Data realisasi kegiatan belum tersedia.",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )

        Text(
            "Untuk menampilkan persentase realisasi, ringkasan evaluasi, dan rekomendasi kalibrasi kapasitas, aplikasi perlu memiliki data kegiatan yang sudah terlaksana dan belum terlaksana.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}
