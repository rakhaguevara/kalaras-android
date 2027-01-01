package com.example.smartcalendar.ui

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Ajakan
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.data.Sesi
import com.example.smartcalendar.mvvm.BaseViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class KerangkaUiState(
    /** Null until the saved session is read, so no screen flashes before the right one. */
    val sesi: Sesi? = null,
    /** Invitations that wait for the user, counted on the bell. */
    val jumlahNotifikasi: Int = 0,
)

sealed interface KerangkaEvent {
    data object SelesaikanOnboarding : KerangkaEvent
}

/** Decides between onboarding, login, and the tabs. */
class KerangkaViewModel(private val preferensi: PreferensiRepository, repo: KalenderRepository) :
    BaseViewModel<KerangkaUiState, KerangkaEvent, Nothing>(KerangkaUiState()) {
    init {
        preferensi.sesi.onEach { sesi ->
            ubah { it.copy(sesi = sesi) }
        }.launchIn(viewModelScope)
        repo.keadaan.onEach { keadaan ->
            ubah { ui -> ui.copy(jumlahNotifikasi = keadaan.grup.sumOf { it.ajakan.count(Ajakan::perluAku) }) }
        }.launchIn(viewModelScope)
    }

    override fun tangani(event: KerangkaEvent) = when (event) {
        KerangkaEvent.SelesaikanOnboarding -> {
            viewModelScope.launch { preferensi.selesaikanOnboarding() }
            Unit
        }
    }
}
