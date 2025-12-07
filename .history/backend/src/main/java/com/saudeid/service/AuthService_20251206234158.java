package com.saudeid.service;

import com.saudeid.dto.*;
import com.saudeid.model.Patient;
import com.saudeid.model.PlanStatus;
import com.saudeid.repository.PatientRepository;
import com.saudeid.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;

/**
 * Service responsável pela lógica de autenticação e registro de pacientes.
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    /**
     * Registra um novo paciente no sistema
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        
        // Validações de negócio
        if (patientRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("E-mail já cadastrado");
        }
        
        if (patientRepository.existsByCpf(request.getCpf())) {
            throw new RuntimeException("CPF já cadastrado");
        }
        
        // Gera o código único do SaúdeID
        String saudeIdCode = generateSaudeIdCode(request.getCpf());
        
        // Cria o paciente
        Patient patient = new Patient();
        patient.setFullName(request.getFullName());
        patient.setCpf(request.getCpf());
        patient.setBirthDate(request.getBirthDate());
        patient.setEmail(request.getEmail());
        patient.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        patient.setHealthInsuranceProvider(request.getHealthInsuranceProvider());
        patient.setHealthPlanNumber(request.getHealthPlanNumber());
        patient.setPlanStatus(PlanStatus.ATIVO);
        patient.setSaudeIdCode(saudeIdCode);
        
        // Salva no banco
        Patient savedPatient = patientRepository.save(patient);
        
        // Gera o token JWT
        String token = jwtService.generateToken(savedPatient.getEmail());
        
        // Retorna a resposta
        return AuthResponse.builder()
                .token(token)
                .message("Cadastro realizado com sucesso")
                .patient(mapToPatientResponse(savedPatient))
                .build();
    }
    
    /**
     * Autentica um paciente no sistema
     */
    public AuthResponse login(LoginRequest request) {
        
        // Autentica usando o Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        
        // Se chegou aqui, a autenticação foi bem-sucedida
        Patient patient = patientRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado"));
        
        // Gera o token JWT
        String token = jwtService.generateToken(patient.getEmail());
        
        // Retorna a resposta
        return AuthResponse.builder()
                .token(token)
                .message("Login realizado com sucesso")
                .patient(mapToPatientResponse(patient))
                .build();
    }
    
    /**
     * Gera um código único do SaúdeID baseado no CPF + UUID
     * Usa SHA-256 e Base64 para criar um código compacto e único
     */
    private String generateSaudeIdCode(String cpf) {
        try {
            String input = cpf + UUID.randomUUID().toString();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            
            // Converte para Base64 URL-safe e pega os primeiros 32 caracteres
            String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
            return encoded.substring(0, 32);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erro ao gerar código SaúdeID", e);
        }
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
