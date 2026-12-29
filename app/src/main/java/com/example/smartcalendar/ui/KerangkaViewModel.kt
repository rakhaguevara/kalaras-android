package com.example.smartcalendar.ui

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.mvvm.BaseViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/** State of the app shell: the top bar and the snackbar shared by all screens. */
data class KerangkaUiState(val kapasitasJam: Double, val pesan: String? = null)

sealed interface KerangkaEvent {
    /** A flow screen finished; [pesan] is shown after returning. */
    data class TampilkanPesan(val pesan: String) : KerangkaEvent
    data object PesanDitampilkan : KerangkaEvent
}

class KerangkaViewModel(repo: KalenderRepository) :
    BaseViewModel<KerangkaUiState, KerangkaEvent, Nothing>(
        KerangkaUiState(repo.keadaan.value.profil.kapasitasJam),
    ) {
    init {
        repo.keadaan.onEach { keadaan ->
            ubah { it.copy(kapasitasJam = keadaan.profil.kapasitasJam) }
        }.launchIn(viewModelScope)
    }

    override fun tangani(event: KerangkaEvent) = when (event) {
        is KerangkaEvent.TampilkanPesan -> ubah { it.copy(pesan = event.pesan) }
        KerangkaEvent.PesanDitampilkan -> ubah { it.copy(pesan = null) }
    }
}
