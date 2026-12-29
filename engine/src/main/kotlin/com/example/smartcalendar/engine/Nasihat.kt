package com.example.smartcalendar.engine

/**
 * F17 advice from templates, never from the LLM. Supportive, no blame, no medical claims.
 * [perluDukungan] comes from [perluSaranDukungan] and takes priority over the category.
 */
fun nasihat(kategori: KategoriBeban, perluDukungan: Boolean): String = when {
    perluDukungan ->
        "Beberapa hari terakhir terasa berat. Coba kurangi beban lewat cek kegiatan atau pecah tugas, " +
            "dan ceritakan ke orang terdekat atau layanan konseling kampus bila kamu mau."

    kategori == KategoriBeban.OVERLOAD ->
        "Hari ini berat. Lihat apakah ada kegiatan yang bisa digeser atau dicicil di hari yang lebih lega."

    kategori == KategoriBeban.PADAT ->
        "Harimu cukup padat. Pilih satu hal yang paling penting dulu; sisanya boleh menunggu."

    else ->
        "Harimu masih lega. Kalau ada tugas yang bisa dicicil, ini waktu yang pas."
}
