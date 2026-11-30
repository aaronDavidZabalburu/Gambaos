package com.gambaos.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    // ---------- Por persona ----------

    // Tareas asignadas a un usuario
    List<Tarea> findByResponsable(Usuario responsable);

    // Tareas creadas por un usuario
    List<Tarea> findByCreador(Usuario creador);

    // Cuántas tareas tiene un responsable
    long countByResponsable(Usuario responsable);

    // Mis tareas con una prioridad concreta
    List<Tarea> findByResponsableAndPrioridad(Usuario responsable, PrioridadTarea prioridad);

    // ---------- Por dato de la tarea ----------

    // Tareas con una prioridad concreta
    List<Tarea> findByPrioridad(PrioridadTarea prioridad);

    // Tareas por título exacto, sin distinguir mayúsculas
    List<Tarea> findByTituloIgnoreCase(String titulo);

    // ---------- Por tablero ----------

    // Todas las tareas de un tablero (vista del profesorado)
    List<Tarea> findBySolucion(Solucion solucion);

    // Buscador sobre todo el tablero (vista del profesorado)
    List<Tarea> findBySolucionAndTituloContainingIgnoreCase(Solucion solucion, String titulo);

    // Mis tareas en un tablero
    List<Tarea> findBySolucionAndResponsable(Solucion solucion, Usuario responsable);

    // Buscador: mis tareas de un tablero cuyo título contenga el texto
    List<Tarea> findBySolucionAndResponsableAndTituloContainingIgnoreCase(
            Solucion solucion, Usuario responsable, String titulo);

    // Tareas de un tablero sin responsable (tareas libres)
    List<Tarea> findBySolucionAndResponsableIsNull(Solucion solucion);

    // Tareas de un tablero sin movimiento desde una fecha (riesgo de bloqueo)
    @Query("""
        SELECT t FROM Tarea t
        WHERE t.solucion = :solucion
          AND NOT EXISTS (
              SELECT s FROM Seguimiento s
              WHERE s.tarea = t AND s.fechaEntrada >= :limite
          )
        """)
    List<Tarea> findSinMovimientoDesde(@Param("solucion") Solucion solucion,
                                       @Param("limite") LocalDateTime limite);
    
    @Query("""
            SELECT DISTINCT t FROM Tarea t
            LEFT JOIN FETCH t.solucion s
            LEFT JOIN FETCH s.reto
            LEFT JOIN FETCH s.equipo
            LEFT JOIN FETCH t.seguimientos seg
            LEFT JOIN FETCH seg.fase
            WHERE t.responsable = :responsable
            ORDER BY t.id DESC
            """)
        List<Tarea> findByResponsableConDetalle(@Param("responsable") Usuario responsable);
}