package com.example.smartcalendar.ui.masuk

import android.annotation.SuppressLint
import android.app.Activity
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.smartcalendar.BuildConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

private const val TAG = "Akun"
private const val BATAS_DETIK = 60L

/**
 * The web client id that the Google services plugin generates from google-services.json. Looked up by
 * name because it only exists once Google sign-in is configured in Firebase.
 */
@SuppressLint("DiscouragedApi")
private fun Activity.idKlienWeb(): String? {
    val id = resources.getIdentifier("default_web_client_id", "string", packageName)
    return if (id == 0) null else getString(id)
}

/** Shows Google's account picker and returns what the ViewModel should do with the answer. */
internal suspend fun pilihAkunGoogle(activity: Activity): MasukEvent {
    val idKlien = activity.idKlienWeb()
        ?: return MasukEvent.GagalLuar("Masuk dengan Google belum disiapkan di aplikasi ini.")
    val gagal = MasukEvent.GagalLuar("Masuk dengan Google belum berhasil. Coba lagi.")
    val permintaan = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(idKlien).build())
        .build()
    return try {
        val kredensial = CredentialManager.create(activity).getCredential(activity, permintaan).credential
        if (kredensial is CustomCredential &&
            kredensial.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val token = GoogleIdTokenCredential.createFrom(kredensial.data).idToken
            MasukEvent.Kredensial(GoogleAuthProvider.getCredential(token, null))
        } else {
            gagal
        }
    } catch (_: GetCredentialCancellationException) {
        MasukEvent.GagalLuar(null)
    } catch (galat: GetCredentialException) {
        Log.w(TAG, galat.javaClass.simpleName)
        gagal
    }
}

/** Asks Firebase to send the SMS; [jawab] receives the outcome, possibly more than once. */
internal fun kirimKodeSms(activity: Activity, nomor: String, jawab: (MasukEvent) -> Unit) {
    val balasan = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        // Some phones read the SMS themselves and skip the code page.
        override fun onVerificationCompleted(kredensial: PhoneAuthCredential) =
            jawab(MasukEvent.Kredensial(kredensial))

        override fun onCodeSent(idVerifikasi: String, token: PhoneAuthProvider.ForceResendingToken) =
            jawab(MasukEvent.KodeTerkirim(idVerifikasi))

        override fun onVerificationFailed(galat: FirebaseException) {
            // The message names setup problems (billing, SMS region, SHA-1); debug builds only.
            Log.w(TAG, if (BuildConfig.DEBUG) galat.toString() else galat.javaClass.simpleName)
            val pesan = when (galat) {
                is FirebaseNetworkException -> "Tidak ada koneksi internet."
                is FirebaseTooManyRequestsException -> "Terlalu banyak percobaan. Coba lagi nanti."
                else -> "SMS belum bisa dikirim. Periksa nomornya, atau coba lagi nanti."
            }
            jawab(MasukEvent.GagalLuar(pesan))
        }
    }
    PhoneAuthProvider.verifyPhoneNumber(
        PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
            .setPhoneNumber(nomor)
            .setTimeout(BATAS_DETIK, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(balasan)
            .build(),
    )
}
