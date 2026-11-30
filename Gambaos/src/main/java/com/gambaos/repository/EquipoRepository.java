package com.gambaos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gambaos.domain.Equipo;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {

	// Útil para evitar duplicados al crear equipos o para búsquedas exactas
	Optional<Equipo> findByNombreIgnoreCase(String nombre);

	boolean existsByNombreIgnoreCase(String nombre);

	Optional<Equipo> findByCodigoInvitacionIgnoreCase(String codigoInvitacion);

	boolean existsByCodigoInvitacionIgnoreCase(String codigoInvitacion);

}
