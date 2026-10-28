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

	//Encontrar tarea por responsable
	List<Tarea>findByResponsable(Usuario responsable);	
	
	//Encontrar tarea por creador
	List<Tarea>findByCreador(Usuario creador);
	
	//Encontrar por prioridadDeTarea
	List<Tarea>findByPrioridad(PrioridadTarea prioridad);
	
	//Encontrar una tarea por su titulo
	List<Tarea>findByTituloIgnoreCase(String titulo);
	
	//Contar las tareas de un responsable
	long countTareasByResponsable(Usuario responsable);
	
	//Encontrar por solucion
	List<Tarea>findBySolucion(Solucion solucion);	
	
	List<Tarea> findBySolucionAndTituloContainingIgnoreCase(Solucion solucion, String titulo);	
	
	//Tareas de un tablero sin movimiento desde una fecha (riesgo de bloqueo)
	@Query("""
		SELECT t FROM Tarea t
		WHERE t.solucion = :solucion
		  AND NOT EXISTS (
		      SELECT s FROM Seguimiento s
		      WHERE s.tarea = t AND s.fecha >= :limite
		  )
		""")
	List<Tarea> findSinMovimientoDesde(@Param ("solucion") Solucion solucion,
	                                   @Param("limite") LocalDateTime  limite);		
}