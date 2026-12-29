package com.example.smartcalendar.ui.komponen

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Thin line icons drawn in-house on a 24-unit grid (DESIGN-PWA: one consistent stroke family).
 * Color comes from Icon's tint, so the stroke color here does not matter.
 */
object Ikon {
    val Tambah = ikon("tambah") {
        garis(12f, 5f, 12f, 19f)
        garis(5f, 12f, 19f, 12f)
    }
    val Kurang = ikon("kurang") { garis(5f, 12f, 19f, 12f) }
    val Tutup = ikon("tutup") {
        garis(6f, 6f, 18f, 18f)
        garis(18f, 6f, 6f, 18f)
    }
    val Kiri = ikon("kiri") {
        moveTo(15f, 6f)
        lineTo(9f, 12f)
        lineTo(15f, 18f)
    }
    val Kanan = ikon("kanan") {
        moveTo(9f, 6f)
        lineTo(15f, 12f)
        lineTo(9f, 18f)
    }
    val Centang = ikon("centang") {
        moveTo(5f, 12.5f)
        lineTo(10f, 17.5f)
        lineTo(19f, 7f)
    }

    val Kalender = ikon("kalender") {
        kotak(4f, 5f, 20f, 20f)
        garis(4f, 10f, 20f, 10f)
        garis(8f, 3f, 8f, 7f)
        garis(16f, 3f, 16f, 7f)
    }
    val Beban = ikon("beban") {
        garis(6f, 20f, 6f, 13f)
        garis(12f, 20f, 12f, 6f)
        garis(18f, 20f, 18f, 10f)
        garis(3f, 20f, 21f, 20f)
    }
    val Tugas = ikon("tugas") {
        moveTo(4f, 6.5f)
        lineTo(5.5f, 8f)
        lineTo(8f, 5f)
        moveTo(4f, 12.5f)
        lineTo(5.5f, 14f)
        lineTo(8f, 11f)
        moveTo(4f, 18.5f)
        lineTo(5.5f, 20f)
        lineTo(8f, 17f)
        garis(11f, 6.5f, 20f, 6.5f)
        garis(11f, 12.5f, 20f, 12.5f)
        garis(11f, 18.5f, 20f, 18.5f)
    }
    val Profil = ikon("profil") {
        lingkaran(12f, 8f, 4f)
        moveTo(4.5f, 20f)
        curveTo(5.5f, 16f, 8.5f, 14f, 12f, 14f)
        curveTo(15.5f, 14f, 18.5f, 16f, 19.5f, 20f)
    }

    /** Safe status: check in a circle. */
    val Aman = ikon("aman") {
        lingkaran(12f, 12f, 9f)
        moveTo(8f, 12.5f)
        lineTo(11f, 15.5f)
        lineTo(16f, 9f)
    }

    /** Caution status: triangle with a mark. */
    val Segitiga = ikon("segitiga") {
        moveTo(12f, 3.5f)
        lineTo(21f, 19.5f)
        lineTo(3f, 19.5f)
        close()
        garis(12f, 9.5f, 12f, 13.5f)
        garis(12f, 16.5f, 12f, 16.6f)
    }

    /** Alert status: exclamation in a circle. */
    val Seru = ikon("seru") {
        lingkaran(12f, 12f, 9f)
        garis(12f, 7.5f, 12f, 13f)
        garis(12f, 16.4f, 12f, 16.5f)
    }

    val Jam = ikon("jam") {
        lingkaran(12f, 12f, 8.5f)
        moveTo(12f, 7.5f)
        lineTo(12f, 12f)
        lineTo(15f, 14f)
    }
    val Lokasi = ikon("lokasi") {
        moveTo(12f, 21f)
        curveTo(8f, 16.5f, 5.5f, 13f, 5.5f, 10f)
        curveTo(5.5f, 6.4f, 8.4f, 3.5f, 12f, 3.5f)
        curveTo(15.6f, 3.5f, 18.5f, 6.4f, 18.5f, 10f)
        curveTo(18.5f, 13f, 16f, 16.5f, 12f, 21f)
        close()
        lingkaran(12f, 10f, 2.5f)
    }
    val Hapus = ikon("hapus") {
        garis(4f, 7f, 20f, 7f)
        moveTo(9f, 7f)
        lineTo(9.5f, 4f)
        lineTo(14.5f, 4f)
        lineTo(15f, 7f)
        moveTo(6f, 7f)
        lineTo(7f, 20f)
        lineTo(17f, 20f)
        lineTo(18f, 7f)
    }

    /** AI marker: a four-point spark. Used only next to AI content. */
    val Kilau = ikon("kilau") {
        moveTo(12f, 3f)
        curveTo(12.6f, 8.4f, 15.6f, 11.4f, 21f, 12f)
        curveTo(15.6f, 12.6f, 12.6f, 15.6f, 12f, 21f)
        curveTo(11.4f, 15.6f, 8.4f, 12.6f, 3f, 12f)
        curveTo(8.4f, 11.4f, 11.4f, 8.4f, 12f, 3f)
        close()
    }
    val Dokumen = ikon("dokumen") {
        moveTo(6f, 3f)
        lineTo(14f, 3f)
        lineTo(19f, 8f)
        lineTo(19f, 21f)
        lineTo(6f, 21f)
        close()
        moveTo(14f, 3f)
        lineTo(14f, 8f)
        lineTo(19f, 8f)
        garis(9f, 13f, 16f, 13f)
        garis(9f, 17f, 14f, 17f)
    }
}

private fun ikon(nama: String, isi: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f)
        .path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = isi,
        )
        .build()

private fun PathBuilder.garis(x1: Float, y1: Float, x2: Float, y2: Float) {
    moveTo(x1, y1)
    lineTo(x2, y2)
}

private fun PathBuilder.kotak(x1: Float, y1: Float, x2: Float, y2: Float) {
    moveTo(x1 + 2f, y1)
    lineTo(x2 - 2f, y1)
    quadTo(x2, y1, x2, y1 + 2f)
    lineTo(x2, y2 - 2f)
    quadTo(x2, y2, x2 - 2f, y2)
    lineTo(x1 + 2f, y2)
    quadTo(x1, y2, x1, y2 - 2f)
    lineTo(x1, y1 + 2f)
    quadTo(x1, y1, x1 + 2f, y1)
    close()
}

private fun PathBuilder.lingkaran(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = cx + r, y1 = cy)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = cx - r, y1 = cy)
    close()
}
