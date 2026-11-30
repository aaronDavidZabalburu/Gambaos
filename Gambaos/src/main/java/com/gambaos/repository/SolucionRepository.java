package com.gambaos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Reto;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.keys.SolucionId;

public interface SolucionRepository extends JpaRepository<Solucion, SolucionId> {

    // Todos los tableros de un equipo
    List<Solucion> findByEquipo(Equipo equipo);

    // Todos los tableros de un reto (listado global del docente)
    List<Solucion> findByReto(Reto reto);

    // El tablero de un equipo en un reto (único, por eso Optional)
    Optional<Solucion> findByEquipoAndReto(Equipo equipo, Reto reto);

    // Comprobar si un equipo ya tiene tablero en un reto
    boolean existsByEquipoAndReto(Equipo equipo, Reto reto);

    // Cuántos equipos participan en un reto
    long countByReto(Reto reto);

    // Tableros de un reto con alguna tarea sin responsable
    @Query("""
        SELECT s FROM Solucion s
        WHERE s.reto = :reto
          AND EXISTS (
              SELECT t FROM Tarea t
              WHERE t.solucion = s AND t.responsable IS NULL
          )
        """)
    List<Solucion> findConTareasSinResponsable(@Param("reto") Reto reto);
}