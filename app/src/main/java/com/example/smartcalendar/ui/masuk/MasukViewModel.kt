package com.example.smartcalendar.ui.masuk

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.AkunRepository
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.mvvm.BaseViewModel
import kotlinx.coroutines.launch

private val POLA_EMAIL = Regex("""[^@\s]+@[^@\s]+\.[^@\s]+""")

private val POLA_NOMOR = Regex("""\+[1-9]\d{8,14}""")
private const val PANJANG_KODE = 6

/** "0812-3456" and "62812..." become the international form Firebase needs; Indonesia is assumed. */
internal fun nomorBaku(isian: String): String {
    val angka = isian.filter { it.isDigit() || it == '+' }
    return when {
        angka.startsWith("+") -> angka
        angka.startsWith("62") -> "+$angka"
        else -> "+62${angka.removePrefix("0")}"
    }
}

/** Firebase rejects shorter passwords. */
private const val SANDI_MIN = 6

// Worded so it does not reveal whether an email has an account.
private const val TAUTAN_DIKIRIM =
    "Kalau email itu terdaftar, tautan atur ulang sudah dikirim. Cek juga folder spam."

internal class MasukViewModel(
    private val akun: AkunRepository,
    private val preferensi: PreferensiRepository,
) :
    BaseViewModel<MasukUiState, MasukEvent, MasukEfek>(MasukUiState()) {

    override fun tangani(event: MasukEvent) = when (event) {
        is MasukEvent.Buka -> buka(event.mode)
        is MasukEvent.IsiEmail -> ubah { it.copy(email = event.email, galat = null, info = null) }
        is MasukEvent.IsiSandi -> ubah { it.copy(sandi = event.sandi, galat = null) }
        is MasukEvent.IsiUlangiSandi -> ubah { it.copy(ulangiSandi = event.sandi, galat = null) }
        is MasukEvent.IsiNomor -> ubah { it.copy(nomor = event.nomor, galat = null) }
        is MasukEvent.IsiKode -> ubah { it.copy(kode = event.kode.take(PANJANG_KODE), galat = null) }
        MasukEvent.Kirim -> bilaSenggang { periksa() }
        MasukEvent.MasukGoogle -> bilaSenggang { mintaLuar(MasukEfek.BukaGoogle) }
        MasukEvent.CobaDemo -> bilaSenggang { viewModelScope.launch { selesai() } }
        is MasukEvent.Kredensial -> hubungi { akun.masukKredensial(event.kredensial) }
        is MasukEvent.KodeTerkirim -> bukaKode(event.idVerifikasi)
        is MasukEvent.GagalLuar -> ubah { it.copy(memproses = false, galat = event.pesan) }
    }

    private fun bilaSenggang(aksi: () -> Unit) {
        if (!state.value.memproses) aksi()
    }

    /** The email and number are kept when moving between pages; secrets and messages are not. */
    private fun buka(mode: ModeMasuk) {
        // Waiting for an SMS can be abandoned: its callbacks are not guaranteed to come back.
        if (state.value.memproses && state.value.mode != ModeMasuk.TELEPON) return
        ubah { MasukUiState(mode = mode, email = it.email, nomor = it.nomor) }
    }

    private fun bukaKode(idVerifikasi: String) {
        if (state.value.mode != ModeMasuk.TELEPON) return
        ubah { it.copy(mode = ModeMasuk.KODE, idVerifikasi = idVerifikasi, memproses = false, galat = null) }
    }

    private fun periksa() {
        val isian = state.value
        when (isian.mode) {
            ModeMasuk.TELEPON -> periksaNomor(isian)
            ModeMasuk.KODE -> periksaKode(isian)
            else -> periksaEmail(isian)
        }
    }

    private fun periksaNomor(isian: MasukUiState) {
        val nomor = nomorBaku(isian.nomor)
        if (POLA_NOMOR.matches(nomor)) {
            mintaLuar(MasukEfek.KirimSms(nomor))
        } else {
            ubah { it.copy(galat = "Isi nomor HP yang benar, misalnya 081234567890.") }
        }
    }

    private fun periksaKode(isian: MasukUiState) {
        if (isian.kode.length == PANJANG_KODE) {
            hubungi { akun.masukKode(isian.idVerifikasi, isian.kode) }
        } else {
            ubah { it.copy(galat = "Kode berisi $PANJANG_KODE angka.") }
        }
    }

    private fun periksaEmail(isian: MasukUiState) {
        val email = isian.email.trim()
        val galat = when {
            !POLA_EMAIL.matches(email) -> "Isi email yang benar, misalnya nama@kampus.ac.id."
            isian.mode == ModeMasuk.LUPA -> null
            isian.sandi.length < SANDI_MIN -> "Kata sandi minimal $SANDI_MIN karakter."
            isian.mode == ModeMasuk.DAFTAR && isian.sandi != isian.ulangiSandi -> "Kedua kata sandi belum sama."
            else -> null
        }
        when {
            galat != null -> ubah { it.copy(galat = galat, info = null) }
            isian.mode == ModeMasuk.LUPA -> hubungi(info = TAUTAN_DIKIRIM) { akun.kirimAturUlang(email) }
            isian.mode == ModeMasuk.DAFTAR -> hubungi { akun.daftar(email, isian.sandi) }
            else -> hubungi { akun.masuk(email, isian.sandi) }
        }
    }

    private fun mintaLuar(efek: MasukEfek) {
        ubah { it.copy(memproses = true, galat = null, info = null) }
        kirim(efek)
    }

    /** Calls Firebase. With [info] the user stays on the page; without it, success opens the app. */
    private fun hubungi(info: String? = null, panggil: suspend () -> String?) {
        ubah { it.copy(memproses = true, galat = null, info = null) }
        viewModelScope.launch {
            val galat = panggil()
            when {
                galat != null -> ubah { it.copy(memproses = false, galat = galat) }
                info != null -> ubah { it.copy(memproses = false, info = info) }
                else -> selesai()
            }
        }
    }

    private suspend fun selesai() {
        preferensi.masuk()
        // This ViewModel outlives the screen: leave nothing typed behind for after a logout.
        ubah { MasukUiState() }
    }
}
