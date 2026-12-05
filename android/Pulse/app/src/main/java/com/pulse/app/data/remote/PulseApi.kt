
package com.pulse.app.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PulseApi {

    @POST("auth/otp/request")
    suspend fun requestOtp(
        @Body body: OtpRequest
    ): OtpRequestResponse

    @POST("auth/otp/verify")
    suspend fun verifyOtp(
        @Body body: OtpVerifyRequest
    ): OtpVerifyResponse

    @GET("wallet")
    suspend fun getWallet(): WalletResponse

    @POST("wallet/topups")
    suspend fun topUp(
        @Body body: TopUpRequest
    ): WalletResponse

    @POST("calls")
    suspend fun startCall(
        @Body body: StartCallRequest
    ): CallResponse

    @POST("calls/{id}/heartbeat")
    suspend fun heartbeat(
        @Path("id") callId: String
    ): CallResponse

    @POST("calls/{id}/end")
    suspend fun endCall(
        @Path("id") callId: String
    ): CallResponse
}
