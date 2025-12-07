package com.saudeid.dto;

import com.saudeid.model.PlanStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para dados da carteirinha digital (simplificado)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardResponse {
    private String fullName;
    private String healthInsuranceProvider;
    private String healthPlanNumber;
    private PlanStatus planStatus;
    private String saudeIdCode;
}
