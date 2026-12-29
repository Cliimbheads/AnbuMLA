package com.cliimbheads.anbumla.network

import swiftPMImport.AnbuMLA.shared.FIRAuth
import swiftPMImport.AnbuMLA.shared.FIRPhoneAuthProvider
import com.cliimbheads.anbumla.model.AuthUser
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

actual class PlatformContext // Empty on iOS

@OptIn(ExperimentalForeignApi::class)
actual class PhoneAuthService actual constructor(context: PlatformContext) {
    private val auth = FIRAuth.auth()

    actual val currentUser: AuthUser?
        get() = auth.currentUser()?.let { AuthUser(it.uid(), it.phoneNumber()) }

    actual suspend fun sendVerificationCode(phoneNumber: String): PhoneAuthEvent =
        suspendCancellableCoroutine { cont ->
            FIRPhoneAuthProvider.provider().verifyPhoneNumber(
                phoneNumber = phoneNumber,
                UIDelegate = null
            ) { verificationID, error ->
                if (!cont.isActive) return@verifyPhoneNumber
                when {
                    error != null -> cont.resume(PhoneAuthEvent.Error(error.localizedDescription))
                    verificationID != null -> cont.resume(PhoneAuthEvent.CodeSent(verificationID))
                    else -> cont.resume(PhoneAuthEvent.Error("Unknown iOS verification error"))
                }
            }
        }

    actual suspend fun verifyOtp(verificationId: String, code: String): Result<AuthUser> =
        suspendCancellableCoroutine { cont ->
            val credential = FIRPhoneAuthProvider.provider()
                .credentialWithVerificationID(verificationId, verificationCode = code)

            auth.signInWithCredential(credential) { result, error ->
                if (!cont.isActive) return@signInWithCredential
                val user = result?.user()
                if (error != null) {
                    cont.resume(Result.failure(Exception(error.localizedDescription)))
                } else if (user != null) {
                    cont.resume(Result.success(AuthUser(user.uid(), user.phoneNumber())))
                } else {
                    cont.resume(Result.failure(Exception("Firebase user is null")))
                }
            }
        }

    actual fun signOut() {
        auth.signOut(null)
    }
}
