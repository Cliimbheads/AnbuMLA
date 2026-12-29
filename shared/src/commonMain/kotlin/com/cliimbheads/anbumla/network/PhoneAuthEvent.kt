package com.cliimbheads.anbumla.network

import com.cliimbheads.anbumla.model.AuthUser

sealed interface PhoneAuthEvent {
    data class CodeSent(val verificationId: String) : PhoneAuthEvent
    data class Verified(val user: AuthUser) : PhoneAuthEvent
    data class Error(val message: String) : PhoneAuthEvent
}