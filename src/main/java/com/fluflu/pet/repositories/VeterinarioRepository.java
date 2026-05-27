package com.fluflu.pet.repositories;
import com.fluflu.pet.entities.Veterinario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface VeterinarioRepository extends JpaRepository<Veterinario, Long> {
    List<Veterinario> findByClinicaId(Long clinicaId);
}
