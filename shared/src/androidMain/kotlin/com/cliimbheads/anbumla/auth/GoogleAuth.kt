package com.cliimbheads.anbumla.auth

import android.annotation.SuppressLint
import android.content.Context
import android.credentials.GetCredentialException
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.cliimbheads.anbumla.shared.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL

actual class GoogleAuth actual constructor(val context: Any) {

    private fun context(): Context = context as Context
    private val credentialManager = CredentialManager.create(context())
    actual suspend fun getGoogleTokenId(): GoogleAuthCredential {
        val googleIdOption = GetGoogleIdOption.Builder()
            // IMPORTANT: Use your server's client ID, not Android client ID
            .setServerClientId(context().getString(R.string.web_client_id))
            .setFilterByAuthorizedAccounts(false)
            .build()
        // Create credential request
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        try {
            // Launch Google Sign-In UI
            val result = credentialManager.getCredential(
                context = context(),
                request = request
            )

            val credential = result.credential

            // Verify credential type
            if (credential is CustomCredential &&
                credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {

                val googleIdTokenCredential = GoogleIdTokenCredential
                    .createFrom(credential.data)

                return GoogleAuthCredential(
                    idToken = googleIdTokenCredential.idToken,
                    accessToken = null // Credential Manager doesn't provide access token
                )
            } else {
                return GoogleAuthCredential()
            }
        } catch (@SuppressLint("NewApi") e: GetCredentialException) {
            println("GoogleAuth: GetCredentialException: ${e.message}")
            return GoogleAuthCredential()
        }
    }
}