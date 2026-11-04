package com.gambaos.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;
import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.dto.response.TareaKanbanDTO;
import com.gambaos.mapper.TareaMapper;
import com.gambaos.repository.SeguimientoRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.TareaRepository;
import com.nimbusds.openid.connect.sdk.Prompt;


@Service
public class TableroService {
	
	private final SeguimientoRepository seguimientoRepository;
	private final TareaRepository tareaRepository;
	private final SolucionRepository solucionRepository;
	
	@Autowired
	public TableroService(SolucionRepository solucionRepository,
						  SeguimientoRepository seguimientoRepository,
						  TareaRepository tareaRepository) {
		this.seguimientoRepository = seguimientoRepository;
		this.tareaRepository = tareaRepository;
		this.solucionRepository = solucionRepository;
	}
	
	
	//Repository de tareas
	@Transactional(readOnly = true)
	public List<TareaKanbanDTO> obtenerTodasLasTareas(){
		return tareaRepository.findAll(Sort.by(Sort.Direction.DESC,"id"))
				.stream()
				.map(TareaMapper::toKanbanDTO)
				.toList(); 
				
	}
	
	@Transactional(readOnly = true)
	public List<TareaKanbanDTO>filtrarTareaPorPrioridad(PrioridadTarea prioridad){
		return tareaRepository.findByPrioridad(prioridad)
				.stream()
				.map(TareaMapper::toKanbanDTO)
				.toList();
	}
	
	@Transactional(readOnly = true)
	public List<TareaKanbanDTO>encontrarPorCreador(Usuario creador){
		return tareaRepository.findByCreador(creador)
				.stream()
				.map(TareaMapper::toKanbanDTO)
				.toList();
	}
	
	@Transactional(readOnly = true)
	public List<TareaKanbanDTO>tareasAsignadasUsuario(Usuario creador){
		return tareaRepository.findByResponsable(creador)
				.stream()
				.map(TareaMapper::toKanbanDTO)
				.toList();
	}
	
	
	
	
	

}
