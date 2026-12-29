package com.cliimbheads.anbumla.auth

import swiftPMImport.AnbuMLA.shared.GIDSignIn
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.crashlytics.crashlytics
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIApplication
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

actual class GoogleAuth actual constructor(context: Any) {
    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun getGoogleTokenId(): GoogleAuthCredential = suspendCoroutine { continuation ->

        val rootUiView = UIApplication.sharedApplication
            .keyWindow?.rootViewController

        if (rootUiView == null) {
            continuation.resume(GoogleAuthCredential())
        } else {
            GIDSignIn.sharedInstance
                .signInWithPresentingViewController(rootUiView) { gidSignInResult, nsError ->
                    if (nsError != null) {
                        val crashlytics = Firebase.crashlytics
                        crashlytics.recordException(Exception("GoogleAuth: Something went wrong during signInWithPresentingViewController $nsError"))
                        continuation.resume(GoogleAuthCredential())
                    } else {
                        val idToken = gidSignInResult?.user?.idToken?.tokenString
                        val accessToken = gidSignInResult?.user?.accessToken?.tokenString
                        val googleAuthCredential = GoogleAuthCredential(
                            idToken = idToken,
                            accessToken = accessToken
                        )
                        continuation.resume(googleAuthCredential)
                    }
                }
        }
    }
}