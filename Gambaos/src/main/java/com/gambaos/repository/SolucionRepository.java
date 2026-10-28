package com.gambaos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gambaos.domain.Solucion;

public interface SolucionRepository extends JpaRepository<Solucion, Long> {
	
}
