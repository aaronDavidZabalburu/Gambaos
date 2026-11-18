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
		return tareaRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream().map(TareaMapper::toKanbanDTO)
				.toList();

	}

	@Transactional(readOnly = true)
	public List<TareaKanbanDTO> filtrarTareaPorPrioridad(PrioridadTarea prioridad) {
		return tareaRepository.findByPrioridad(prioridad).stream().map(TareaMapper::toKanbanDTO).toList();
	}

	@Transactional(readOnly = true)
	public List<TareaKanbanDTO> encontrarPorCreador(Usuario creador) {
		return tareaRepository.findByCreador(creador).stream().map(TareaMapper::toKanbanDTO).toList();
	}

	@Transactional(readOnly = true)
	public List<TareaKanbanDTO> tareasAsignadasUsuario(Usuario creador) {
		return tareaRepository.findByResponsable(creador).stream().map(TareaMapper::toKanbanDTO).toList();
	}


	/**
	 * HU-03: Crear una nueva Tarea en el tablero de un equipo. OJO: Al crearse,
	 * DEBE entrar automáticamente en la fase "PENDIENTE" creando su primer registro
	 * en Seguimiento.
	 */
	@Transactional
	public TareaKanbanDTO crearTarea(TareaCreacionDTO dto, String emailCreadorEnSesion) {

		// 1. Buscar al creador usando el email que nos pasa Spring Security
		Usuario creador = usuarioRepository.findByEmailIgnoreCase(emailCreadorEnSesion)
				.orElseThrow(() -> new RuntimeException("Creador no encontrado"));

		// 2. Buscar al responsable usando el dto.responsableId()
		Usuario responsable = usuarioRepository.findById(dto.responsableId())
				.orElseThrow(() -> new RuntimeException("Responsable no encontrado"));

		// 3. Buscar la Solucion (El tablero) usando las claves compuestas del DTO
		Solucion solucion = solucionRepository.findById(new SolucionId(dto.equipoId(), dto.retoId()))
				.orElseThrow(() -> new RuntimeException("Tablero no encontrado"));

		// 4. Transformar el DTO a Entidad usando nuestro TareaMapper
		Tarea nuevaTarea = TareaMapper.toEntity(dto, solucion, creador, responsable);

		// 5. Guardar la tarea (Hibernate generará el id_tarea)
		nuevaTarea = tareaRepository.save(nuevaTarea);

		// 6. ¡CRÍTICO! Toda tarea nace en la fase "PENDIENTE" (HU-02)
		Fase faseInicial = faseRepository.findByNombreIgnoreCase("PENDIENTE")
				.orElseThrow(() -> new RuntimeException("Fase inicial no configurada en BD"));

		// 7. Crear el primer Seguimiento y guardarlo
		Seguimiento primerPaso = new Seguimiento(nuevaTarea, faseInicial, null);
		seguimientoRepository.save(primerPaso);

		// 8. Refrescar la lista de seguimientos de la tarea en memoria y devolver el
		// DTO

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


	/**
	 * HU-04 y HU-05: Mover la tarea de una fase a otra. Si la fase es BLOQUEADO o
	 * FINALIZADO, exige nota_bloqueo obligatoria.
	 */
	@Transactional
	public TareaKanbanDTO moverTarea(TareaMovimientoDTO dto) {

		Tarea tarea = tareaRepository.findById(dto.tareaId())
				.orElseThrow(() -> new RuntimeException("Tarea no encontrada"));

		Fase nuevaFase = faseRepository.findById(dto.faseDestinoId())
				.orElseThrow(() -> new RuntimeException("Fase no encontrada"));

		// 1. Validación de Negocio (HU-05): ¿Requiere nota técnica obligatoria?
		if ((nuevaFase.getNombre().equals("BLOQUEADO") || nuevaFase.getNombre().equals("FINALIZADO"))
				&& (dto.notaBloqueo() == null || dto.notaBloqueo().isBlank())) {

			throw new IllegalArgumentException(
					"Debes escribir una reflexión técnica al bloquear o finalizar una tarea.");
		}

		// 2. Crear el nuevo registro histórico y guardarlo
		Seguimiento nuevoMovimiento = new Seguimiento(tarea, nuevaFase, dto.notaBloqueo());
		seguimientoRepository.save(nuevoMovimiento);

		// 3. Actualizar la tarea en memoria para que el Mapper coja la nueva fase
		tarea.getSeguimientos().add(0, nuevoMovimiento); // Añadimos al inicio (es el más reciente)

	@Transactional
	public TareaKanbanDTO moverTarea(TareaMovimientoDTO dto, Usuario usuarioEnSesion) {
		Tarea tarea = tareaRepository.findById(dto.tareaId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Tarea no encontrada"));

		// Regla de Negocio: El alumnado solo mueve sus tareas; el profesorado, todas
		boolean esProfesor = usuarioEnSesion.getRol().name().equals("PROFESOR");
		if (!esProfesor && !usuarioEnSesion.getId().equals(tarea.getResponsable().getId())) {
			throw new OperacionNoPermitidaException("No puedes mover una tarea de la que no eres responsable");
		}

		Fase nuevaFase = faseRepository.findById(dto.faseDestinoId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Fase destino no encontrada"));

		Fase actual = tarea.getFaseActual();
		if (actual != null && nuevaFase.getId().equals(actual.getId())) {
			throw new ReglaNegocioException("La tarea ya se encuentra en esa fase");
		}

		// Regla de Negocio: Bloqueo requiere nota técnica
		if ((nuevaFase.getNombre().equals("BLOQUEADO") || nuevaFase.getNombre().equals("FINALIZADO"))
				&& (dto.notaBloqueo() == null || dto.notaBloqueo().isBlank())) {
			throw new ReglaNegocioException("Debes escribir una reflexión técnica al bloquear o finalizar una tarea.");
		}

		Seguimiento nuevoMovimiento = new Seguimiento(tarea, nuevaFase, dto.notaBloqueo());
		seguimientoRepository.save(nuevoMovimiento);
		tarea.getSeguimientos().add(0, nuevoMovimiento);


		return TareaMapper.toKanbanDTO(tarea);
	}


	/**
	 * HU-03: Borrar tarea aplicando las reglas de negocio de Seguridad. Solo el
	 * Creador original o un Docente pueden ejecutar este .delete()
	 */
	@Transactional
	public void eliminarTarea(Long idTarea, Usuario usuarioEnSesion) {

		Tarea tarea = tareaRepository.findById(idTarea).orElseThrow(() -> new RuntimeException("Tarea no encontrada"));

		// Validación de Seguridad: Si el usuario NO es el creador Y NO es profesor...
		if (!tarea.getCreador().getId().equals(usuarioEnSesion.getId())
				&& !usuarioEnSesion.getRol().name().equals("PROFESOR")) {

			throw new SecurityException("No tienes permisos para borrar esta tarea. Solo el creador ("
					+ tarea.getCreador().getNombre() + ") o un docente pueden hacerlo.");
		}

		// Si pasa la validación, borramos. (El historial Seguimiento se borrará en
		// cascada por orphanRemoval=true)
		tareaRepository.delete(tarea);
	}

}

	@Transactional
	public void eliminarTarea(Long idTarea, Usuario usuarioEnSesion) {
		Tarea tarea = tareaRepository.findById(idTarea)
				.orElseThrow(() -> new RecursoNoEncontradoException("Tarea no encontrada"));

		if (!tarea.getCreador().getId().equals(usuarioEnSesion.getId())
				&& !usuarioEnSesion.getRol().name().equals("PROFESOR")) {
			throw new OperacionNoPermitidaException("No tienes permisos para borrar esta tarea. Solo el creador (" 
					+ tarea.getCreador().getNombre() + ") o un docente pueden hacerlo.");
		}

		tareaRepository.delete(tarea);
	}
}
