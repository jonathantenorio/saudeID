package com.saudeid.controller

import com.saudeid.dto.*
import com.saudeid.security.JwtTokenProvider
import com.saudeid.service.PatientService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*

/**
 * Controller para autenticação (registro e login)
 */
@RestController
@RequestMapping("/auth")
class AuthController(
    private val patientService: PatientService,
    private val jwtTokenProvider: JwtTokenProvider,
    private val passwordEncoder: PasswordEncoder
) {

    /**
     * POST /auth/register
     * Registra um novo paciente
     */
    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<Any> {
        return try {
            val patient = patientService.registerPatient(request)
            
            // Gerar token automaticamente após registro
            val token = jwtTokenProvider.generateToken(patient.email, patient.id.toString())
            
            val response = AuthResponse(
                token = token,
                patientId = patient.id.toString(),
                email = patient.email,
                nomeCompleto = patient.nomeCompleto
            )
            
            ResponseEntity.status(HttpStatus.CREATED).body(response)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse(e.message ?: "Erro ao registrar paciente"))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse("Erro interno ao processar registro"))
        }
    }

    /**
     * POST /auth/login
     * Autentica um paciente e retorna token JWT
     */
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<Any> {
        return try {
            val patient = patientService.findByEmail(request.email)
                ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErrorResponse("Email ou senha inválidos"))

            // Verificar senha
            if (!passwordEncoder.matches(request.password, patient.password)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErrorResponse("Email ou senha inválidos"))
            }

            // Gerar token
            val token = jwtTokenProvider.generateToken(patient.email, patient.id.toString())

            val response = AuthResponse(
                token = token,
                patientId = patient.id.toString(),
                email = patient.email,
                nomeCompleto = patient.nomeCompleto
            )

            ResponseEntity.ok(response)
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse("Erro ao processar login"))
        }
    }
}
