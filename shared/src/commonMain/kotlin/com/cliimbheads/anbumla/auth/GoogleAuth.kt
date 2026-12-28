package com.cliimbheads.anbumla.auth

expect class GoogleAuth(context: Any = Unit) {
    suspend fun getGoogleTokenId() : GoogleAuthCredential
}