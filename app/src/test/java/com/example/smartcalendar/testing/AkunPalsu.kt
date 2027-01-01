package com.example.smartcalendar.testing

import com.example.smartcalendar.data.AkunRepository
import com.google.firebase.auth.AuthCredential

/** Records calls; set [galat] to make the next calls fail. */
class AkunPalsu : AkunRepository {
    var galat: String? = null
    val panggilan = mutableListOf<String>()

    override suspend fun masuk(email: String, sandi: String) = catat("masuk $email")

    override suspend fun daftar(email: String, sandi: String) = catat("daftar $email")

    override suspend fun kirimAturUlang(email: String) = catat("atur ulang $email")

    override suspend fun masukKredensial(kredensial: AuthCredential) = catat("kredensial")

    override suspend fun masukKode(idVerifikasi: String, kode: String) = catat("kode $idVerifikasi $kode")

    override fun keluar() {
        panggilan += "keluar"
    }

    override suspend fun hapusAkun() = catat("hapus akun")

    private fun catat(isi: String): String? {
        panggilan += isi
        return galat
    }
}
