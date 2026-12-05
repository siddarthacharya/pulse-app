
package com.pulse.app.data.remote

// OTP request
data class OtpRequest(
    val phone: String
)

// OTP request response
data class OtpRequestResponse(
    val message: String? = null,
    val dev_otp: String? = null,
    val expiresInSeconds: Int? = null
)

// OTP verification
data class OtpVerifyRequest(
    val phone: String,
    val code: String
)

data class UserDto(
    val id: String? = null,
    val phone: String? = null,
    val walletBalance: Int = 0
)

data class OtpVerifyResponse(
    val token: String,
    val user: UserDto? = null
)

// Wallet
data class WalletResponse(
    val walletBalance: Int,
    val currency: String = "INR"
)

data class TopUpRequest(
    val amount: Int
)

// Listener
data class StartCallRequest(
    val listener_id: String
)

data class ListenerDto(
    val id: String? = null,
    val name: String? = null
)

// Call details returned by backend
data class CallDto(
    val id: String,
    val status: String,
    val listener: ListenerDto? = null,
    val elapsedSeconds: Int = 0,
    val billedMinutes: Int = 0,
    val walletBalance: Int = 0,
    val endReason: String? = null
)

// Backend wraps call details inside "call"
data class CallResponse(
    val call: CallDto
)
