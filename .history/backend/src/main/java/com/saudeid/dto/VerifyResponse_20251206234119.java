package com.saudeid.dto;

import com.saudeid.model.PlanStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de resposta para verificação hospitalar
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyResponse {
    private boolean valid;
    private String message;
    private String fullName;
    private String cpf;
    private String healthInsuranceProvider;
    private String healthPlanNumber;
    private PlanStatus planStatus;
}
