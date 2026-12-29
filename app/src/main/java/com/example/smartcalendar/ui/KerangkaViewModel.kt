package com.example.smartcalendar.ui

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.data.Sesi
import com.example.smartcalendar.mvvm.BaseViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/** State of the app shell: the top bar and the snackbar shared by all screens. */
data class KerangkaUiState(
    val kapasitasJam: Double,
    val pesan: String? = null,
    /** Null until the saved session is read, so no screen flashes before the right one. */
    val sesi: Sesi? = null,
)

sealed interface KerangkaEvent {
    /** A flow screen finished; [pesan] is shown after returning. */
    data class TampilkanPesan(val pesan: String) : KerangkaEvent
    data object PesanDitampilkan : KerangkaEvent
    data object SelesaikanOnboarding : KerangkaEvent
}

class KerangkaViewModel(repo: KalenderRepository, private val preferensi: PreferensiRepository) :
    BaseViewModel<KerangkaUiState, KerangkaEvent, Nothing>(
        KerangkaUiState(repo.keadaan.value.profil.kapasitasJam),
    ) {
    init {
        repo.keadaan.onEach { keadaan ->
            ubah { it.copy(kapasitasJam = keadaan.profil.kapasitasJam) }
        }.launchIn(viewModelScope)
        preferensi.sesi.onEach { sesi ->
            ubah { it.copy(sesi = sesi) }
        }.launchIn(viewModelScope)
    }

    override fun tangani(event: KerangkaEvent) = when (event) {
        is KerangkaEvent.TampilkanPesan -> ubah { it.copy(pesan = event.pesan) }
        KerangkaEvent.PesanDitampilkan -> ubah { it.copy(pesan = null) }
        KerangkaEvent.SelesaikanOnboarding -> {
            viewModelScope.launch { preferensi.selesaikanOnboarding() }
            Unit
        }
    }
}
