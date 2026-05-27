package com.fluflu.pet.repositories;

import com.fluflu.pet.entities.Laudo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LaudoRepository extends JpaRepository<Laudo, Long> {
    Optional<Laudo> findByAgendamentoId(Long agendamentoId);
    boolean existsByAgendamentoId(Long agendamentoId);
}
