package com.saudeid.repository

import com.saudeid.model.Patient
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

/**
 * Repository para operações de banco de dados com Patient
 */
@Repository
interface PatientRepository : JpaRepository<Patient, UUID> {
    
    /**
     * Busca paciente por email (usado no login)
     */
    fun findByEmail(email: String): Optional<Patient>
    
    /**
     * Busca paciente pelo código SaúdeID (usado na validação do hospital)
     */
    fun findBySaudeIdCode(saudeIdCode: String): Optional<Patient>
    
    /**
     * Verifica se já existe paciente com o CPF informado
     */
    fun existsByCpf(cpf: String): Boolean
    
    /**
     * Verifica se já existe paciente com o email informado
     */
    fun existsByEmail(email: String): Boolean
}
