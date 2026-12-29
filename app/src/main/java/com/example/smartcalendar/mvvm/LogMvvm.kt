package com.example.smartcalendar.core.mvvm

/**
 * One switch for tracing every screen. The app sets [tulis] in debug builds; it stays null in
 * release builds and JVM tests, so messages are never even built there.
 */
object LogMvvm {
    var tulis: ((String) -> Unit)? = null

    const val TAG = "MVVM"
    private const val MAKS = 2_000

    fun catat(sumber: String, jenis: String, isi: () -> Any?) {
        tulis?.invoke("$sumber $jenis ${isi().toString().take(MAKS)}")
    }
}
