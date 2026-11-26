package com.gambaos.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gambaos.domain.Fase;
import com.gambaos.domain.Seguimiento;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.domain.keys.SolucionId;
import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.dto.request.TareaMovimientoDTO;
import com.gambaos.dto.response.TareaKanbanDTO;
import com.gambaos.exception.OperacionNoPermitidaException;
import com.gambaos.exception.RecursoNoEncontradoException;
import com.gambaos.exception.ReglaNegocioException;
import com.gambaos.mapper.TareaMapper;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.SeguimientoRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.TareaRepository;
import com.gambaos.repository.UsuarioRepository;

@Service
public class TableroService {

	private final SeguimientoRepository seguimientoRepository;
	private final TareaRepository tareaRepository;
	private final SolucionRepository solucionRepository;
	private final FaseRepository faseRepository;
	private final UsuarioRepository usuarioRepository;

	@Autowired
	public TableroService(SolucionRepository solucionRepository, SeguimientoRepository seguimientoRepository,
			TareaRepository tareaRepository, FaseRepository faseRepository, UsuarioRepository usuarioRepository) {
		this.seguimientoRepository = seguimientoRepository;
		this.tareaRepository = tareaRepository;
		this.solucionRepository = solucionRepository;
		this.faseRepository = faseRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Transactional(readOnly = true)
	public List<TareaKanbanDTO> obtenerTodasLasTareas() {
		return tareaRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
				.map(TareaMapper::toKanbanDTO)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<TareaKanbanDTO> filtrarTareaPorPrioridad(PrioridadTarea prioridad) {
		return tareaRepository.findByPrioridad(prioridad).stream()
				.map(TareaMapper::toKanbanDTO)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<TareaKanbanDTO> encontrarPorCreador(Usuario creador) {
		return tareaRepository.findByCreador(creador).stream()
				.map(TareaMapper::toKanbanDTO)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<TareaKanbanDTO> tareasAsignadasUsuario(Usuario creador) {
		return tareaRepository.findByResponsable(creador).stream()
				.map(TareaMapper::toKanbanDTO)
				.toList();
	}

	@Transactional
	public TareaKanbanDTO crearTarea(TareaCreacionDTO dto, String emailCreadorEnSesion) {
		Usuario creador = usuarioRepository.findByEmailIgnoreCase(emailCreadorEnSesion)
				.orElseThrow(() -> new RecursoNoEncontradoException("Creador no encontrado"));

		Usuario responsable = usuarioRepository.findById(dto.responsableId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Responsable no encontrado"));

		Solucion solucion = solucionRepository.findById(new SolucionId(dto.equipoId(), dto.retoId()))
				.orElseThrow(() -> new RecursoNoEncontradoException("Tablero no encontrado para ese equipo y reto"));

		Tarea nuevaTarea = TareaMapper.toEntity(dto, solucion, creador, responsable);
		nuevaTarea = tareaRepository.save(nuevaTarea);

		Fase faseInicial = faseRepository.findByNombreIgnoreCase("PENDIENTE")
				.orElseThrow(() -> new RecursoNoEncontradoException("Fase inicial PENDIENTE no configurada en BD"));

		Seguimiento primerPaso = new Seguimiento(nuevaTarea, faseInicial, null);
		seguimientoRepository.save(primerPaso);

		nuevaTarea.getSeguimientos().add(primerPaso);
		return TareaMapper.toKanbanDTO(nuevaTarea);
	}

	@Transactional
	public TareaKanbanDTO editarTarea(Long idTarea, String titulo, String descripcion, PrioridadTarea prioridad,
			Long responsableId, Long faseDestinoId, String notaBloqueo, Usuario usuarioEnSesion) {

		Tarea tarea = tareaRepository.findById(idTarea)
				.orElseThrow(() -> new RecursoNoEncontradoException("Tarea no encontrada"));

		boolean esProfesor = usuarioEnSesion.getRol() == RolUsuario.PROFESOR;
		boolean esCreador = tarea.getCreador().getId().equals(usuarioEnSesion.getId());
		boolean esResponsable = tarea.getResponsable().getId().equals(usuarioEnSesion.getId());

		if (!esProfesor && !esCreador && !esResponsable) {
			throw new OperacionNoPermitidaException("No tienes permisos para editar esta tarea.");
		}

		tarea.setTitulo(titulo.trim());
		tarea.setDescripcion(descripcion);
		tarea.setPrioridad(prioridad);

		if (responsableId != null && !tarea.getResponsable().getId().equals(responsableId)) {
			Usuario nuevoResponsable = usuarioRepository.findById(responsableId)
					.orElseThrow(() -> new RecursoNoEncontradoException("Responsable no encontrado"));
			tarea.setResponsable(nuevoResponsable);
		}

		tareaRepository.save(tarea);

		// Si en el formulario de edición también se cambió la fase, delegamos en moverTarea
		Fase faseActual = tarea.getFaseActual();
		if (faseDestinoId != null && (faseActual == null || !faseActual.getId().equals(faseDestinoId))) {
			return moverTarea(new TareaMovimientoDTO(idTarea, faseDestinoId, notaBloqueo), usuarioEnSesion);
		}

		return TareaMapper.toKanbanDTO(tarea);
	}

	@Transactional
	public TareaKanbanDTO moverTarea(TareaMovimientoDTO dto, Usuario usuarioEnSesion) {
		Tarea tarea = tareaRepository.findById(dto.tareaId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Tarea no encontrada"));

		boolean esProfesor = usuarioEnSesion.getRol() == RolUsuario.PROFESOR;
		if (!esProfesor && !usuarioEnSesion.getId().equals(tarea.getResponsable().getId())) {
			throw new OperacionNoPermitidaException("No puedes mover una tarea de la que no eres responsable");
		}

		Fase nuevaFase = faseRepository.findById(dto.faseDestinoId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Fase destino no encontrada"));

		Fase actual = tarea.getFaseActual();
		if (actual != null && nuevaFase.getId().equals(actual.getId())) {
			throw new ReglaNegocioException("La tarea ya se encuentra en esa fase");
		}

		if ((nuevaFase.getNombre().equalsIgnoreCase("BLOQUEADO") || nuevaFase.getNombre().equalsIgnoreCase("FINALIZADO"))
				&& (dto.notaBloqueo() == null || dto.notaBloqueo().isBlank())) {
			throw new ReglaNegocioException("Debes escribir una reflexión técnica al bloquear o finalizar una tarea.");
		}

		Seguimiento nuevoMovimiento = new Seguimiento(tarea, nuevaFase, dto.notaBloqueo());
		seguimientoRepository.save(nuevoMovimiento);
		tarea.getSeguimientos().add(0, nuevoMovimiento);

		return TareaMapper.toKanbanDTO(tarea);
	}

	@Transactional
	public void eliminarTarea(Long idTarea, Usuario usuarioEnSesion) {
		Tarea tarea = tareaRepository.findById(idTarea)
				.orElseThrow(() -> new RecursoNoEncontradoException("Tarea no encontrada"));

		if (!tarea.getCreador().getId().equals(usuarioEnSesion.getId())
				&& usuarioEnSesion.getRol() != RolUsuario.PROFESOR) {
			throw new OperacionNoPermitidaException("No tienes permisos para borrar esta tarea. Solo el creador ("
					+ tarea.getCreador().getNombre() + ") o un docente pueden hacerlo.");
		}

		tareaRepository.delete(tarea);
	}
}