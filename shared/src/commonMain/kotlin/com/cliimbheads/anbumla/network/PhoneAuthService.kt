package com.cliimbheads.anbumla.network

import com.cliimbheads.anbumla.model.AuthUser

expect class PhoneAuthService(context: PlatformContext) {
    val currentUser: AuthUser?
    suspend fun sendVerificationCode(phoneNumber: String): PhoneAuthEvent
    suspend fun verifyOtp(verificationId: String, code: String): Result<AuthUser>
    fun signOut()
}

expect class PlatformContext