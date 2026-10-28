package com.gambaos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gambaos.domain.Seguimiento;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;


public interface SeguimientoRepository extends JpaRepository<Seguimiento, Long> {
	
	// Paso 4: historial completo de una tarea, del más reciente al más antiguo
	List<Seguimiento> findByTareaOrderByFechaDesc(Tarea tarea);

	// Último seguimiento de una tarea: define su estado actual (Zero-State)
	Optional<Seguimiento> findFirstByTareaOrderByFechaDesc(Tarea tarea);

	// Seguimientos escritos por un usuario
	List<Seguimiento> findByAutor(Usuario autor);
	
	//Ver si String estado no va generar fallos
	List<Seguimiento> findByTareaAndEstadoOrderByFechaDesc(Tarea tarea, String estado);

	long countByTareaAndEstado(Tarea tarea, String estado);

	
	// Actividad reciente de un tablero: los últimos 10 movimientos
	List<Seguimiento> findTop10ByTarea_SolucionOrderByFechaDesc(Solucion solucion);

	
	
}
