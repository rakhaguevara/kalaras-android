package com.example.smartcalendar.core.mvvm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/** Delivers a ViewModel's one-shot effects while the screen is started. */
@Composable
fun <T> KumpulkanEfek(efek: Flow<T>, tangani: (T) -> Unit) {
    val pemilik = LocalLifecycleOwner.current
    val penangan by rememberUpdatedState(tangani)
    LaunchedEffect(efek, pemilik) {
        pemilik.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) { efek.collect { penangan(it) } }
        }
    }
}
