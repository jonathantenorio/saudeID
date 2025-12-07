package com.saudeid.app.data.remote

import com.saudeid.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * Interface da API SaúdeID
 */
interface SaudeIdApi {

    /**
     * POST /auth/register
     * Registra um novo paciente
     */
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    /**
     * POST /auth/login
     * Autentica um paciente
     */
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    /**
     * GET /me
     * Retorna dados do paciente autenticado
     */
    @GET("me")
    suspend fun getMe(@Header("Authorization") token: String): Response<Patient>

    /**
     * GET /card
     * Retorna dados da carteirinha digital
     */
    @GET("card")
    suspend fun getCard(@Header("Authorization") token: String): Response<Card>

    /**
     * GET /verify/{saudeIdCode}
     * Verifica um paciente pelo código (público)
     */
    @GET("verify/{saudeIdCode}")
    suspend fun verify(@Path("saudeIdCode") saudeIdCode: String): Response<VerifyResponse>
}
