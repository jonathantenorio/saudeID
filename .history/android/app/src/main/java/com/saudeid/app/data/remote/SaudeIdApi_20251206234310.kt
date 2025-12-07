package com.saudeid.app.data.remote

import com.saudeid.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * Interface que define os endpoints da API SaúdeID
 */
interface SaudeIdApi {
    
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
    
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
    
    @GET("me")
    suspend fun getMe(@Header("Authorization") token: String): Response<PatientResponse>
    
    @GET("card")
    suspend fun getCard(@Header("Authorization") token: String): Response<CardResponse>
    
    @GET("verify/{saudeIdCode}")
    suspend fun verify(@Path("saudeIdCode") saudeIdCode: String): Response<VerifyResponse>
}
