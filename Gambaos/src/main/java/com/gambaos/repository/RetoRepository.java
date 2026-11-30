package com.gambaos.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.gambaos.domain.Reto;

public interface RetoRepository extends JpaRepository<Reto, Long> {

    // Fundamental para evitar crear duplicados de retos en el DataInitializer
    Optional<Reto> findByTituloIgnoreCase(String titulo);
    
    boolean existsByTituloIgnoreCase(String titulo);
    
    Optional<Reto> findFirstByOrderByIdAsc();
}