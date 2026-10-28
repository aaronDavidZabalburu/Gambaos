package com.gambaos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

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
	
	List<Tarea>findBysolucionAndTarea(Solucion solucion, Tarea tarea);
	
	
	
	
	
}