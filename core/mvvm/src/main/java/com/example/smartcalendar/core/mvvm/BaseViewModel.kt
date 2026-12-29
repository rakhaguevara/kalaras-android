package com.example.smartcalendar.core.mvvm

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Base of every screen ViewModel. Data flows one way:
 *
 *     View --event--> [onEvent] --> [tangani] --> [ubah] --> [state] --> View
 *                                           \--> [kirim] --> [efek] --> View (once)
 *
 * For debugging, put a breakpoint in the ViewModel's `tangani`, or filter Logcat by tag "MVVM" to
 * see each event, the state it produced, and the effects sent.
 *
 * @param S everything the screen draws.
 * @param E everything the user can do on the screen.
 * @param F one-shot results, such as closing the screen.
 */
abstract class BaseViewModel<S : Any, E : Any, F : Any>(awal: S) : ViewModel() {
    private val _state = MutableStateFlow(awal)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _efek = Channel<F>(Channel.BUFFERED)
    val efek: Flow<F> = _efek.receiveAsFlow()

    private val nama: String get() = this::class.simpleName.orEmpty()

    /** The only entry point from the View. */
    fun onEvent(event: E) {
        LogMvvm.catat(nama, "event") { event }
        tangani(event)
    }

    protected abstract fun tangani(event: E)

    /** The only way to change the state. */
    protected fun ubah(perubahan: (S) -> S) {
        val lama = _state.getAndUpdate(perubahan)
        if (lama != _state.value) LogMvvm.catat(nama, "state") { _state.value }
    }

    protected fun kirim(efek: F) {
        LogMvvm.catat(nama, "efek") { efek }
        _efek.trySend(efek)
    }
}
