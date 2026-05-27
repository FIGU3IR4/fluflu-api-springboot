package com.fluflu.pet.repositories;
import com.fluflu.pet.entities.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    List<Agendamento> findByPetId(Long petId);
    List<Agendamento> findByVeterinarioId(Long veterinarioId);
}
