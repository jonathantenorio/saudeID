package com.saudeid.dto;

import com.saudeid.model.PlanStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO de resposta com dados do paciente (sem senha)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponse {
    private Long id;
    private String fullName;
    private String cpf;
    private LocalDate birthDate;
    private String email;
    private String healthInsuranceProvider;
    private String healthPlanNumber;
    private PlanStatus planStatus;
    private String saudeIdCode;
}
