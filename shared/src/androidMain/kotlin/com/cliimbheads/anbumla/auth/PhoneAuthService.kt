package com.cliimbheads.anbumla.network

import android.app.Activity
import com.cliimbheads.anbumla.model.AuthUser
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

actual class PlatformContext(val activity: Activity)

actual class PhoneAuthService actual constructor(private val context: PlatformContext) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    actual val currentUser: AuthUser?
        get() = auth.currentUser?.let { AuthUser(it.uid, it.phoneNumber) }

    actual suspend fun sendVerificationCode(phoneNumber: String): PhoneAuthEvent =
        suspendCancellableCoroutine { cont ->
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    auth.signInWithCredential(credential).addOnCompleteListener { task ->
                        if (!cont.isActive) return@addOnCompleteListener
                        val user = task.result?.user
                        if (task.isSuccessful && user != null) {
                            cont.resume(PhoneAuthEvent.Verified(AuthUser(user.uid, user.phoneNumber)))
                        } else {
                            cont.resume(PhoneAuthEvent.Error(task.exception?.message ?: "Auto-verification failed"))
                        }
                    }
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    if (cont.isActive) cont.resume(PhoneAuthEvent.Error(e.message ?: "Verification failed"))
                }

                override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    resendToken = token
                    if (cont.isActive) cont.resume(PhoneAuthEvent.CodeSent(verificationId))
                }
            }

            val builder = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(context.activity)
                .setCallbacks(callbacks)

            resendToken?.let { builder.setForceResendingToken(it) }
            PhoneAuthProvider.verifyPhoneNumber(builder.build())
        }

    actual suspend fun verifyOtp(verificationId: String, code: String): Result<AuthUser> = runCatching {
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        val user = auth.signInWithCredential(credential).await().user
            ?: error("Firebase user is null")
        AuthUser(user.uid, user.phoneNumber)
    }

    actual fun signOut() = auth.signOut()
}
