package com.saudeid.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para registro de novo paciente
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    
    @NotBlank(message = "Nome completo é obrigatório")
    private String fullName;
    
    @NotBlank(message = "CPF é obrigatório")
    private String cpf;
    
    @NotNull(message = "Data de nascimento é obrigatória")
    private LocalDate birthDate;
    
    @Email(message = "E-mail inválido")
    @NotBlank(message = "E-mail é obrigatório")
    private String email;
    
    @NotBlank(message = "Senha é obrigatória")
    private String password;
    
    @NotBlank(message = "Operadora do plano é obrigatória")
    private String healthInsuranceProvider;
    
    @NotBlank(message = "Número do plano é obrigatório")
    private String healthPlanNumber;
}
