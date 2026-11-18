package com.gambaos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gambaos.domain.Fase;

public interface FaseRepository extends JpaRepository<Fase, Long> {

	/*
	 * Fundamental para buscar la fase "BLOQUEADO" o "FINALIZADO" por su nombre
	 * exacto
	 */
	Optional<Fase> findByNombreIgnoreCase(String nombre);

	/*
	 * Cuando el frontend te pida pintar las columnas del Kanban,
	 * debes mandárselas siempre ordenadas por su campo 'orden' (1, 2, 3, 4). 
	 */ 
	List<Fase> findAllByOrderByOrdenAsc();
	
	Optional<Fase>findFirstByOrderByOrdenAsc();


}
