package com.saudeid.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Entidade que representa um paciente no sistema SaúdeID.
 * Contém todos os dados necessários para identificação e validação do plano de saúde.
 */
@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Patient {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Nome completo é obrigatório")
    @Column(nullable = false)
    private String fullName;
    
    @NotBlank(message = "CPF é obrigatório")
    @Column(nullable = false, unique = true, length = 11)
    private String cpf;
    
    @NotNull(message = "Data de nascimento é obrigatória")
    @Column(nullable = false)
    private LocalDate birthDate;
    
    @Email(message = "E-mail inválido")
    @NotBlank(message = "E-mail é obrigatório")
    @Column(nullable = false, unique = true)
    private String email;
    
    @NotBlank(message = "Senha é obrigatória")
    @Column(nullable = false)
    private String passwordHash;
    
    @Column(nullable = false)
    private String healthInsuranceProvider; // Operadora do plano
    
    @Column(nullable = false)
    private String healthPlanNumber; // Número do plano
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlanStatus planStatus = PlanStatus.ATIVO;
    
    /**
     * Código único do SaúdeID - será usado no QR Code
     * Gerado automaticamente no momento do cadastro
     */
    @Column(nullable = false, unique = true, length = 64)
    private String saudeIdCode;
    
    @Column(nullable = false, updatable = false)
    private LocalDate createdAt;
    
    @Column(nullable = false)
    private LocalDate updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }
}
