package com.saudeid.security;

import com.saudeid.model.Patient;
import com.saudeid.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * Service que carrega os dados do usuário para autenticação.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    
    private final PatientRepository patientRepository;
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Paciente não encontrado com email: " + email));
        
        // Retorna um UserDetails com email e senha hash
        return new User(patient.getEmail(), patient.getPasswordHash(), new ArrayList<>());
    }
}
