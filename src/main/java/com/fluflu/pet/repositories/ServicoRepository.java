package com.fluflu.pet.repositories;
import com.fluflu.pet.entities.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ServicoRepository extends JpaRepository<Servico, Long> {
    List<Servico> findByClinicaId(Long clinicaId);
}
