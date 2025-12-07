package com.saudeid.app.data.model

data class RegisterRequest(
    val fullName: String,
    val cpf: String,
    val birthDate: String,  // formato: yyyy-MM-dd
    val email: String,
    val password: String,
    val healthInsuranceProvider: String,
    val healthPlanNumber: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String?,
    val message: String,
    val patient: PatientResponse?
)

data class PatientResponse(
    val id: Long,
    val fullName: String,
    val cpf: String,
    val birthDate: String,
    val email: String,
    val healthInsuranceProvider: String,
    val healthPlanNumber: String,
    val planStatus: String,
    val saudeIdCode: String
)

data class CardResponse(
    val fullName: String,
    val healthInsuranceProvider: String,
    val healthPlanNumber: String,
    val planStatus: String,
    val saudeIdCode: String
)

data class VerifyResponse(
    val valid: Boolean,
    val message: String,
    val fullName: String?,
    val cpf: String?,
    val healthInsuranceProvider: String?,
    val healthPlanNumber: String?,
    val planStatus: String?
)
