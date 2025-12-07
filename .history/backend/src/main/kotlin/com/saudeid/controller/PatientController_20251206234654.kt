package com.saudeid.controller

import com.saudeid.dto.CardResponse
import com.saudeid.dto.ErrorResponse
import com.saudeid.dto.PatientResponse
import com.saudeid.dto.VerifyResponse
import com.saudeid.service.PatientService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import java.util.*

/**
 * Controller para operações relacionadas ao paciente
 */
@RestController
class PatientController(
    private val patientService: PatientService
) {

    /**
     * GET /me
     * Retorna dados do paciente autenticado
     */
    @GetMapping("/me")
    fun getMe(authentication: Authentication): ResponseEntity<Any> {
        return try {
            val userId = authentication.principal as String
            val patient = patientService.findById(UUID.fromString(userId))
                ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ErrorResponse("Paciente não encontrado"))

            val response = patientService.toPatientResponse(patient)
            ResponseEntity.ok(response)
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse("Erro ao buscar dados do paciente"))
        }
    }

    /**
     * GET /card
     * Retorna dados da carteirinha digital do paciente autenticado
     */
    @GetMapping("/card")
    fun getCard(authentication: Authentication): ResponseEntity<Any> {
        return try {
            val userId = authentication.principal as String
            val card = patientService.getCard(UUID.fromString(userId))
            ResponseEntity.ok(card)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(e.message ?: "Paciente não encontrado"))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse("Erro ao buscar carteirinha"))
        }
    }

    /**
     * GET /verify/{saudeIdCode}
     * Endpoint público para o hospital verificar um paciente
     */
    @GetMapping("/verify/{saudeIdCode}")
    fun verify(@PathVariable saudeIdCode: String): ResponseEntity<VerifyResponse> {
        val response = patientService.verifyBySaudeIdCode(saudeIdCode)
        return ResponseEntity.ok(response)
    }
}
