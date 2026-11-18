package com.gambaos.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gambaos.domain.Fase;
import com.gambaos.domain.Seguimiento;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.dto.request.TareaMovimientoDTO;
import com.gambaos.dto.response.SeguimientoDTO;
import com.gambaos.dto.response.TareaKanbanDTO;
import com.gambaos.mapper.SeguimientoMapper;
import com.gambaos.mapper.TareaMapper;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.SeguimientoRepository;
import com.gambaos.repository.TareaRepository;

@Service
@Transactional(readOnly = true)
public class TareaSeguimientoService {

    private static final String FASE_BLOQUEADO = "BLOQUEADO";

    private final TareaRepository tareaRepository;
    private final SeguimientoRepository seguimientoRepository;
    private final FaseRepository faseRepository;

    public TareaSeguimientoService(TareaRepository tareaRepository,
                                   SeguimientoRepository seguimientoRepository,
                                   FaseRepository faseRepository) {
        this.tareaRepository = tareaRepository;
        this.seguimientoRepository = seguimientoRepository;
        this.faseRepository = faseRepository;
    }

    // Historial completo de una tarea, del más reciente al más antiguo
    public List<SeguimientoDTO> historialDeTarea(Long idTarea) {
        Tarea tarea = buscarTarea(idTarea);
        return seguimientoRepository.findByTareaOrderByFechaEntradaDesc(tarea)
                .stream()
                .map(SeguimientoMapper::toDto)
                .toList();
    }

 // Mover una tarea: añade un seguimiento y la fase actual cambia sola
    @Transactional
    public TareaKanbanDTO moverTarea(TareaMovimientoDTO dto, Usuario yo) {
        Tarea tarea = buscarTarea(dto.tareaId());

        // El alumnado solo mueve sus tareas; el profesorado, todas
        boolean esProfesor = yo.getRol() == RolUsuario.PROFESOR;
        if (!esProfesor && !yo.equals(tarea.getResponsable())) {
            throw new AccessDeniedException("No puedes mover una tarea que no es tuya");
        }

        Fase destino = faseRepository.findById(dto.faseDestinoId())
                .orElseThrow(() -> new IllegalArgumentException("La fase no existe"));

        Fase actual = tarea.getFaseActual();
        if (actual != null && destino.getId().equals(actual.getId())) {
            throw new IllegalStateException("La tarea ya está en esa fase");
        }

        // Para bloquear una tarea hay que explicar el motivo
        boolean esBloqueo = FASE_BLOQUEADO.equalsIgnoreCase(destino.getNombre());
        if (esBloqueo && (dto.notaBloqueo() == null || dto.notaBloqueo().isBlank())) {
            throw new IllegalArgumentException("Indica el motivo del bloqueo");
        }

        Seguimiento nuevo = new Seguimiento();
        nuevo.setTarea(tarea);
        nuevo.setFase(destino);
        nuevo.setFechaEntrada(LocalDateTime.now());
        seguimientoRepository.save(nuevo);

        // La lista va del más reciente al más antiguo: el nuevo tiene que ser el primero.
        // Sin esto, la tarjeta que devuelves seguiría mostrando la fase anterior.
        tarea.getSeguimientos().add(0, nuevo);

        return TareaMapper.toKanbanDTO(tarea);
    }

    private Tarea buscarTarea(Long idTarea) {
        return tareaRepository.findById(idTarea)
                .orElseThrow(() -> new IllegalArgumentException("Tarea no encontrada o no existe"));
    }
}