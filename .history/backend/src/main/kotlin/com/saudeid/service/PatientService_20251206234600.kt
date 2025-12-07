package com.saudeid.service

import com.saudeid.dto.*
import com.saudeid.model.Patient
import com.saudeid.model.PlanStatus
import com.saudeid.repository.PatientRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

/**
 * Service com a lógica de negócio relacionada aos pacientes
 */
@Service
class PatientService(
    private val patientRepository: PatientRepository,
    private val passwordEncoder: PasswordEncoder
) {

    /**
     * Registra um novo paciente
     * Valida se CPF e email já não existem
     */
    @Transactional
    fun registerPatient(request: RegisterRequest): Patient {
        // Validar se CPF já existe
        if (patientRepository.existsByCpf(request.cpf)) {
            throw IllegalArgumentException("CPF já cadastrado")
        }

        // Validar se email já existe
        if (patientRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email já cadastrado")
        }

        // Converter data
        val dataNascimento = LocalDate.parse(request.dataNascimento, DateTimeFormatter.ISO_LOCAL_DATE)

        // Criar paciente
        val patient = Patient(
            nomeCompleto = request.nomeCompleto,
            cpf = request.cpf,
            dataNascimento = dataNascimento,
            email = request.email,
            password = passwordEncoder.encode(request.password),
            operadora = request.operadora,
            numeroPlano = request.numeroPlano,
            status = PlanStatus.ATIVO
            // saudeIdCode é gerado automaticamente
        )

        return patientRepository.save(patient)
    }

    /**
     * Busca paciente por email
     */
    fun findByEmail(email: String): Patient? {
        return patientRepository.findByEmail(email).orElse(null)
    }

    /**
     * Busca paciente por ID
     */
    fun findById(id: UUID): Patient? {
        return patientRepository.findById(id).orElse(null)
    }

    /**
     * Converte Patient para PatientResponse (sem senha)
     */
    fun toPatientResponse(patient: Patient): PatientResponse {
        return PatientResponse(
            id = patient.id.toString(),
            nomeCompleto = patient.nomeCompleto,
            cpf = patient.cpf,
            dataNascimento = patient.dataNascimento.toString(),
            email = patient.email,
            operadora = patient.operadora,
            numeroPlano = patient.numeroPlano,
            status = patient.status.name,
            saudeIdCode = patient.saudeIdCode
        )
    }

    /**
     * Retorna dados para a carteirinha digital
     */
    fun getCard(patientId: UUID): CardResponse {
        val patient = findById(patientId)
            ?: throw IllegalArgumentException("Paciente não encontrado")

        return CardResponse(
            nomeCompleto = patient.nomeCompleto,
            operadora = patient.operadora,
            numeroPlano = patient.numeroPlano,
            status = patient.status.name,
            saudeIdCode = patient.saudeIdCode,
            cpf = patient.cpf,
            dataNascimento = patient.dataNascimento.toString()
        )
    }

    /**
     * Verifica um paciente pelo código SaúdeID (para o hospital)
     */
    fun verifyBySaudeIdCode(saudeIdCode: String): VerifyResponse {
        val patient = patientRepository.findBySaudeIdCode(saudeIdCode).orElse(null)

        if (patient == null) {
            return VerifyResponse(
                nomeCompleto = "",
                operadora = "",
                numeroPlano = "",
                status = "",
                cpf = "",
                dataNascimento = "",
                valid = false,
                message = "Código SaúdeID inválido ou não encontrado"
            )
        }

        return VerifyResponse(
            nomeCompleto = patient.nomeCompleto,
            operadora = patient.operadora,
            numeroPlano = patient.numeroPlano,
            status = patient.status.name,
            cpf = patient.cpf,
            dataNascimento = patient.dataNascimento.toString(),
            valid = patient.status == PlanStatus.ATIVO,
            message = when (patient.status) {
                PlanStatus.ATIVO -> "Plano ativo. Paciente pode ser atendido."
                PlanStatus.SUSPENSO -> "Plano suspenso. Verificar com a operadora."
                PlanStatus.CANCELADO -> "Plano cancelado. Paciente não pode ser atendido."
            }
        )
    }
}
