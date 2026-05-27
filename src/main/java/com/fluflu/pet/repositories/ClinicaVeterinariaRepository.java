package com.fluflu.pet.repositories;
import com.fluflu.pet.entities.ClinicaVeterinaria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ClinicaVeterinariaRepository extends JpaRepository<ClinicaVeterinaria, Long> {
    Optional<ClinicaVeterinaria> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByCnpj(String cnpj);
}
