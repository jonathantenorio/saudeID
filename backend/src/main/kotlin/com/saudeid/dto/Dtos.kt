package com.saudeid.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import java.time.LocalDate

/**
 * DTO para registro de novo paciente
 */
data class RegisterRequest(
    @field:NotBlank(message = "Nome completo é obrigatório")
    val nomeCompleto: String,

    @field:NotBlank(message = "CPF é obrigatório")
    @field:Pattern(regexp = "\\d{11}", message = "CPF deve conter 11 dígitos")
    val cpf: String,

    @field:NotBlank(message = "Data de nascimento é obrigatória")
    val dataNascimento: String, // formato: yyyy-MM-dd

    @field:NotBlank(message = "Email é obrigatório")
    @field:Email(message = "Email inválido")
    val email: String,

    @field:NotBlank(message = "Senha é obrigatória")
    val password: String,

    @field:NotBlank(message = "Operadora é obrigatória")
    val operadora: String,

    @field:NotBlank(message = "Número do plano é obrigatório")
    val numeroPlano: String
)

/**
 * DTO para login
 */
data class LoginRequest(
    @field:NotBlank(message = "Email é obrigatório")
    @field:Email(message = "Email inválido")
    val email: String,

    @field:NotBlank(message = "Senha é obrigatória")
    val password: String
)

/**
 * Resposta após autenticação bem-sucedida
 */
data class AuthResponse(
    val token: String,
    val type: String = "Bearer",
    val patientId: String,
    val email: String,
    val nomeCompleto: String
)

/**
 * Dados completos do paciente (sem senha)
 */
data class PatientResponse(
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
 * Dados para a carteirinha digital
 */
data class CardResponse(
    val nomeCompleto: String,
    val operadora: String,
    val numeroPlano: String,
    val status: String,
    val saudeIdCode: String,
    val cpf: String,
    val dataNascimento: String
)

/**
 * Resposta da verificação (para o hospital)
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
 * Resposta genérica de erro
 */
data class ErrorResponse(
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
