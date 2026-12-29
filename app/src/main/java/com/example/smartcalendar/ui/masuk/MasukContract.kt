package com.example.smartcalendar.ui.masuk

import com.google.firebase.auth.AuthCredential

internal enum class ModeMasuk { MASUK, DAFTAR, LUPA, TELEPON, KODE }

internal data class MasukUiState(
    val mode: ModeMasuk = ModeMasuk.MASUK,
    val email: String = "",
    val sandi: String = "",
    val ulangiSandi: String = "",
    val nomor: String = "",
    val kode: String = "",
    /** Given by Firebase once the SMS is sent. */
    val idVerifikasi: String = "",
    val galat: String? = null,
    val info: String? = null,
    /** Waiting for Firebase or Google; the form ignores further presses. */
    val memproses: Boolean = false,
) {
    // The MVVM log prints every state: never print passwords, codes, or phone numbers.
    override fun toString() = "MasukUiState(mode=$mode, memproses=$memproses, galat=$galat, info=$info)"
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

    data class IsiNomor(val nomor: String) : MasukEvent {
        override fun toString() = "IsiNomor"
    }

    data class IsiKode(val kode: String) : MasukEvent {
        override fun toString() = "IsiKode"
    }

    /** The main button of the current page. */
    data object Kirim : MasukEvent
    data object MasukGoogle : MasukEvent
    data object CobaDemo : MasukEvent

    // Answers from the Android side (Google account picker and SMS verification).
    data class Kredensial(val kredensial: AuthCredential) : MasukEvent {
        override fun toString() = "Kredensial"
    }

    data class KodeTerkirim(val idVerifikasi: String) : MasukEvent {
        override fun toString() = "KodeTerkirim"
    }

    /** [pesan] is null when the user simply closed the dialog. */
    data class GagalLuar(val pesan: String?) : MasukEvent
}

/** Work that needs the Activity. */
internal sealed interface MasukEfek {
    data object BukaGoogle : MasukEfek

    data class KirimSms(val nomor: String) : MasukEfek {
        override fun toString() = "KirimSms"
    }
}
