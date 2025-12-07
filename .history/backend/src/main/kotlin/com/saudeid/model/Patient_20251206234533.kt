package com.saudeid.model

import jakarta.persistence.*
import java.time.LocalDate
import java.util.*

/**
 * Entidade que representa o paciente/usuário do SaúdeID
 */
@Entity
@Table(name = "patients")
data class Patient(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @Column(nullable = false)
    var nomeCompleto: String,

    @Column(nullable = false, unique = true)
    val cpf: String,

    @Column(nullable = false)
    val dataNascimento: LocalDate,

    @Column(nullable = false, unique = true)
    val email: String,

    @Column(nullable = false)
    var password: String,

    @Column(nullable = false)
    var operadora: String,

    @Column(nullable = false)
    var numeroPlano: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: PlanStatus = PlanStatus.ATIVO,

    /**
     * Código único para o QR Code
     * Gerado automaticamente no momento do cadastro
     */
    @Column(nullable = false, unique = true, updatable = false)
    val saudeIdCode: String = UUID.randomUUID().toString().replace("-", "").substring(0, 16)
)

/**
 * Status do plano de saúde
 */
enum class PlanStatus {
    ATIVO,
    SUSPENSO,
    CANCELADO
}
