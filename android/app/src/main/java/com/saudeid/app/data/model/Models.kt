package com.saudeid.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * Request para registro de novo paciente
 */
data class RegisterRequest(
    val nomeCompleto: String,
    val cpf: String,
    val dataNascimento: String, // formato: yyyy-MM-dd
    val email: String,
    val password: String,
    val operadora: String,
    val numeroPlano: String
)

/**
 * Request para login
 */
data class LoginRequest(
    val email: String,
    val password: String
)

/**
 * Resposta de autenticação
 */
data class AuthResponse(
    val token: String,
    val type: String,
    val patientId: String,
    val email: String,
    val nomeCompleto: String
)

/**
 * Dados do paciente
 */
data class Patient(
    val id: String,
    val nomeCompleto: String,
    val cpf: String,
    val dataNascimento: String,
    val email: String,
    val operadora: String,
    val numeroPlano: String,
    val status: String,
    val saudeIdCode: String
)

/**
 * Dados da carteirinha
 */
data class Card(
    val nomeCompleto: String,
    val operadora: String,
    val numeroPlano: String,
    val status: String,
    val saudeIdCode: String,
    val cpf: String,
    val dataNascimento: String
)

/**
 * Resposta da verificação
 */
data class VerifyResponse(
    val nomeCompleto: String,
    val operadora: String,
    val numeroPlano: String,
    val status: String,
    val cpf: String,
    val dataNascimento: String,
    val valid: Boolean,
    val message: String
)

/**
 * Resposta de erro
 */
data class ErrorResponse(
    val message: String,
    val timestamp: Long
)
