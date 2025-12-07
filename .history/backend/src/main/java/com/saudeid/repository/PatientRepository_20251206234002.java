package com.saudeid.repository;

import com.saudeid.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository para acesso aos dados de pacientes.
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    
    /**
     * Busca paciente por e-mail (usado no login)
     */
    Optional<Patient> findByEmail(String email);
    
    /**
     * Busca paciente pelo código único do SaúdeID (usado na validação hospitalar)
     */
    Optional<Patient> findBySaudeIdCode(String saudeIdCode);
    
    /**
     * Verifica se já existe paciente com o CPF informado
     */
    boolean existsByCpf(String cpf);
    
    /**
     * Verifica se já existe paciente com o e-mail informado
     */
    boolean existsByEmail(String email);
}
