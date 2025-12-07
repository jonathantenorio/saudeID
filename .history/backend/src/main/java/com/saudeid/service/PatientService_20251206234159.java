package com.saudeid.service;

import com.saudeid.dto.CardResponse;
import com.saudeid.dto.PatientResponse;
import com.saudeid.dto.VerifyResponse;
import com.saudeid.model.Patient;
import com.saudeid.model.PlanStatus;
import com.saudeid.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Service responsável pela lógica de negócio relacionada aos pacientes.
 */
@Service
@RequiredArgsConstructor
public class PatientService {
    
    private final PatientRepository patientRepository;
    
    /**
     * Retorna os dados do paciente autenticado
     */
    public PatientResponse getMe() {
        Patient patient = getCurrentPatient();
        return mapToPatientResponse(patient);
    }
    
    /**
     * Retorna os dados da carteirinha digital do paciente autenticado
     */
    public CardResponse getCard() {
        Patient patient = getCurrentPatient();
        
        return CardResponse.builder()
                .fullName(patient.getFullName())
                .healthInsuranceProvider(patient.getHealthInsuranceProvider())
                .healthPlanNumber(patient.getHealthPlanNumber())
                .planStatus(patient.getPlanStatus())
                .saudeIdCode(patient.getSaudeIdCode())
                .build();
    }
    
    /**
     * Verifica um paciente pelo código SaúdeID (usado pelo hospital)
     */
    public VerifyResponse verify(String saudeIdCode) {
        
        Patient patient = patientRepository.findBySaudeIdCode(saudeIdCode)
                .orElse(null);
        
        if (patient == null) {
            return VerifyResponse.builder()
                    .valid(false)
                    .message("Código SaúdeID não encontrado")
                    .build();
        }
        
        // Verifica o status do plano
        String message;
        switch (patient.getPlanStatus()) {
            case ATIVO:
                message = "Plano ativo e válido";
                break;
            case SUSPENSO:
                message = "ATENÇÃO: Plano suspenso - verificar com operadora";
                break;
            case CANCELADO:
                message = "ATENÇÃO: Plano cancelado - não coberto";
                break;
            default:
                message = "Status desconhecido";
        }
        
        return VerifyResponse.builder()
                .valid(true)
                .message(message)
                .fullName(patient.getFullName())
                .cpf(patient.getCpf())
                .healthInsuranceProvider(patient.getHealthInsuranceProvider())
                .healthPlanNumber(patient.getHealthPlanNumber())
                .planStatus(patient.getPlanStatus())
                .build();
    }
    
    /**
     * Obtém o paciente autenticado do contexto do Spring Security
     */
    private Patient getCurrentPatient() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        
        String email;
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }
        
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado"));
    }
    
    /**
     * Converte Patient para PatientResponse (DTO)
     */
    private PatientResponse mapToPatientResponse(Patient patient) {
        return PatientResponse.builder()
                .id(patient.getId())
                .fullName(patient.getFullName())
                .cpf(patient.getCpf())
                .birthDate(patient.getBirthDate())
                .email(patient.getEmail())
                .healthInsuranceProvider(patient.getHealthInsuranceProvider())
                .healthPlanNumber(patient.getHealthPlanNumber())
                .planStatus(patient.getPlanStatus())
                .saudeIdCode(patient.getSaudeIdCode())
                .build();
    }
}
