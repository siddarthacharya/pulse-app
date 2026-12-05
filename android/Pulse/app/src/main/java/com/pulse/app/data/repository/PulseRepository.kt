
package com.pulse.app.data.repository

import com.pulse.app.data.local.SessionStore
import com.pulse.app.data.remote.*

class PulseRepository(
    private val api: PulseApi,
    private val sessionStore: SessionStore
) {
    // Request mock OTP
    suspend fun requestOtp(phone: String) =
        api.requestOtp(OtpRequest(phone))

    // Verify OTP and save JWT
    suspend fun verifyOtp(
        phone: String,
        code: String
    ): OtpVerifyResponse {
        val result = api.verifyOtp(
            OtpVerifyRequest(phone, code)
        )

        sessionStore.saveToken(result.token)

        return result
    }

    // Get wallet balance
    suspend fun wallet() =
        api.getWallet()

    // Add wallet credits
    suspend fun topUp(amount: Int) =
        api.topUp(TopUpRequest(amount))

    // Start call with listener
    suspend fun startCall(listenerId: String) =
        api.startCall(StartCallRequest(listenerId))

    // Send call heartbeat
    suspend fun heartbeat(callId: String) =
        api.heartbeat(callId)

    // End call
    suspend fun endCall(callId: String) =
        api.endCall(callId)
}
