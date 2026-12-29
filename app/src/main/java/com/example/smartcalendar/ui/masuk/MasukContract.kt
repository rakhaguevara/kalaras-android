package com.example.smartcalendar.ui.masuk

internal enum class ModeMasuk { MASUK, DAFTAR, LUPA }

internal data class MasukUiState(
    val mode: ModeMasuk = ModeMasuk.MASUK,
    val email: String = "",
    val sandi: String = "",
    val ulangiSandi: String = "",
    val galat: String? = null,
    val info: String? = null,
) {
    // The MVVM log prints every state: never print passwords.
    override fun toString() = "MasukUiState(mode=$mode, galat=$galat, info=$info)"
}

internal sealed interface MasukEvent {
    data class Buka(val mode: ModeMasuk) : MasukEvent
    data class IsiEmail(val email: String) : MasukEvent

    data class IsiSandi(val sandi: String) : MasukEvent {
        override fun toString() = "IsiSandi"
    }

    data class IsiUlangiSandi(val sandi: String) : MasukEvent {
        override fun toString() = "IsiUlangiSandi"
    }

    /** The main button of the current page. */
    data object Kirim : MasukEvent
    data object CobaDemo : MasukEvent
}
