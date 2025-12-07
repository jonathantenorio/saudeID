package com.saudeid.controller;

import com.saudeid.dto.CardResponse;
import com.saudeid.dto.PatientResponse;
import com.saudeid.dto.VerifyResponse;
import com.saudeid.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável pelos endpoints relacionados aos pacientes.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PatientController {
    
    private final PatientService patientService;
    
    /**
     * GET /api/me
     * Retorna os dados do paciente autenticado
     * (Requer autenticação - Bearer Token)
     */
    @GetMapping("/me")
    public ResponseEntity<PatientResponse> getMe() {
        try {
            PatientResponse response = patientService.getMe();
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * GET /api/card
     * Retorna os dados da carteirinha digital do paciente autenticado
     * (Requer autenticação - Bearer Token)
     */
    @GetMapping("/card")
    public ResponseEntity<CardResponse> getCard() {
        try {
            CardResponse response = patientService.getCard();
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * GET /api/verify/{saudeIdCode}
     * Verifica um paciente pelo código SaúdeID (usado pelo hospital)
     * (Endpoint público - não requer autenticação)
     */
    @GetMapping("/verify/{saudeIdCode}")
    public ResponseEntity<VerifyResponse> verify(@PathVariable String saudeIdCode) {
        VerifyResponse response = patientService.verify(saudeIdCode);
        return ResponseEntity.ok(response);
    }
}
