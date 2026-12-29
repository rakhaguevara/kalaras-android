package com.example.smartcalendar.ui.masuk

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.mvvm.BaseViewModel
import kotlinx.coroutines.launch

private val POLA_EMAIL = Regex("""[^@\s]+@[^@\s]+\.[^@\s]+""")

/** Firebase rejects shorter passwords. */
private const val SANDI_MIN = 6

internal class MasukViewModel(private val preferensi: PreferensiRepository) :
    BaseViewModel<MasukUiState, MasukEvent, Nothing>(MasukUiState()) {

    override fun tangani(event: MasukEvent) = when (event) {
        // The email is kept when moving between pages; passwords and messages are not.
        is MasukEvent.Buka -> ubah { MasukUiState(mode = event.mode, email = it.email) }
        is MasukEvent.IsiEmail -> ubah { it.copy(email = event.email, galat = null, info = null) }
        is MasukEvent.IsiSandi -> ubah { it.copy(sandi = event.sandi, galat = null) }
        is MasukEvent.IsiUlangiSandi -> ubah { it.copy(ulangiSandi = event.sandi, galat = null) }
        MasukEvent.Kirim -> periksa()
        MasukEvent.CobaDemo -> masuk()
    }

    private fun periksa() {
        val isian = state.value
        val galat = when {
            !POLA_EMAIL.matches(isian.email.trim()) -> "Isi email yang benar, misalnya nama@kampus.ac.id."
            isian.mode == ModeMasuk.LUPA -> null
            isian.sandi.length < SANDI_MIN -> "Kata sandi minimal $SANDI_MIN karakter."
            isian.mode == ModeMasuk.DAFTAR && isian.sandi != isian.ulangiSandi -> "Kedua kata sandi belum sama."
            else -> null
        }
        when {
            galat != null -> ubah { it.copy(galat = galat, info = null) }
            isian.mode == ModeMasuk.LUPA ->
                ubah { it.copy(info = "Versi demo: email atur ulang belum benar-benar dikirim.") }

            else -> masuk()
        }
    }

    private fun masuk() {
        viewModelScope.launch {
            preferensi.masuk()
            // This ViewModel outlives the screen: leave nothing typed behind for after a logout.
            ubah { MasukUiState() }
        }
    }
}
