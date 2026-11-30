package com.gambaos.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.dto.response.SeguimientoDTO;
import com.gambaos.exception.OperacionNoPermitidaException;
import com.gambaos.exception.RecursoNoEncontradoException;
import com.gambaos.mapper.SeguimientoMapper;
import com.gambaos.repository.SeguimientoRepository;
import com.gambaos.repository.TareaRepository;

@Service
@Transactional(readOnly = true)
public class TareaSeguimientoService {

    private final TareaRepository tareaRepository;
    private final SeguimientoRepository seguimientoRepository;

    public TareaSeguimientoService(TareaRepository tareaRepository,
                                   SeguimientoRepository seguimientoRepository) {
        this.tareaRepository = tareaRepository;
        this.seguimientoRepository = seguimientoRepository;
    }

    public List<SeguimientoDTO> historialDeTarea(Long idTarea) {
        Tarea tarea = tareaRepository.findById(idTarea)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tarea con ID " + idTarea + " no encontrada"));

        return seguimientoRepository.findByTareaOrderByFechaEntradaDesc(tarea)
                .stream()
                .map(SeguimientoMapper::toDto)
                .toList();
    }

    public List<SeguimientoDTO> historialDeTarea(Long idTarea, Usuario usuarioEnSesion) {
        Tarea tarea = tareaRepository.findById(idTarea)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tarea con ID " + idTarea + " no encontrada"));

        boolean esProfesor = usuarioEnSesion.getRol() == RolUsuario.PROFESOR;
        Long equipoTareaId = tarea.getSolucion().getEquipo().getId();

        if (!esProfesor && (usuarioEnSesion.getEquipo() == null
                || !usuarioEnSesion.getEquipo().getId().equals(equipoTareaId))) {
            throw new OperacionNoPermitidaException("No tienes permiso para consultar el historial de otro equipo.");
        }

        return seguimientoRepository.findByTareaOrderByFechaEntradaDesc(tarea)
                .stream()
                .map(SeguimientoMapper::toDto)
                .toList();
    }
}