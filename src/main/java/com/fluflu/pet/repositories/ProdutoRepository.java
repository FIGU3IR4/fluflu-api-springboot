package com.fluflu.pet.repositories;
import com.fluflu.pet.entities.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByClinicaId(Long clinicaId);
}
