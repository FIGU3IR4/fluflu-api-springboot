package com.fluflu.pet.repositories;

import com.fluflu.pet.entities.DonoPet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DonoPetRepository extends JpaRepository<DonoPet, Long> {
    Optional<DonoPet> findByLogin(String login);
    boolean existsByLogin(String login);
    boolean existsByCpf(String cpf);
}
