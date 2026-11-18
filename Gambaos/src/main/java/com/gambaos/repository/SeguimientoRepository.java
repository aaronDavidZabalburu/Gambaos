package com.gambaos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gambaos.domain.Seguimiento;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;

public interface SeguimientoRepository extends JpaRepository<Seguimiento, Long> {

    // Historial completo de una tarea, del más reciente al más antiguo
    List<Seguimiento> findByTareaOrderByFechaEntradaDesc(Tarea tarea);

    // Último seguimiento de una tarea: define su estado actual (Zero-State).
    // El id desempata si dos seguimientos tienen la misma fecha.
    Optional<Seguimiento> findFirstByTareaOrderByFechaEntradaDescIdDesc(Tarea tarea);

    // Cambia String por tu enum si Seguimiento.estado es un enum
    List<Seguimiento> findByTareaAndFase_NombreOrderByFechaEntradaDesc(Tarea tarea, String nombreFase);

    long countByTareaAndFase_Nombre(Tarea tarea, String nombreFase);

    // Actividad reciente de un tablero: los últimos 10 movimientos
    List<Seguimiento> findTop10ByTarea_SolucionOrderByFechaEntradaDesc(Solucion solucion);
}