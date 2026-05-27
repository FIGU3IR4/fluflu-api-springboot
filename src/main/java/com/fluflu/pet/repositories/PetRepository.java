package com.fluflu.pet.repositories;
import com.fluflu.pet.entities.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByDonoPetId(Long donoPetId);
}
