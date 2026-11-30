package com.gambaos.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gambaos.domain.Seguimiento;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;
import com.gambaos.dto.request.ResumenTableroDTO;
import com.gambaos.dto.request.ResumenTableroDTO.Actividad;
import com.gambaos.dto.request.ResumenTableroDTO.CargaMiembro;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.SeguimientoRepository;
import com.gambaos.repository.TareaRepository;
import com.gambaos.repository.UsuarioRepository;

@Service
public class ResumenService {
	private static final String FASE_FINAL = "FINALIZADO";

	private final TareaRepository tareaRepository;
	private final SeguimientoRepository seguimientoRepository;
	private final UsuarioRepository usuarioRepository;
	private final FaseRepository faseRepository;

	public ResumenService(TareaRepository tareaRepository, SeguimientoRepository seguimientoRepository,
			UsuarioRepository usuarioRepository, FaseRepository faseRepository) {
		this.tareaRepository = tareaRepository;
		this.seguimientoRepository = seguimientoRepository;
		this.usuarioRepository = usuarioRepository;
		this.faseRepository = faseRepository;
	}

	@Transactional(readOnly = true)
	public ResumenTableroDTO obtenerResumen(Solucion solucion, int dias) {
		LocalDateTime limite = LocalDateTime.now().minusDays(dias);
		List<Tarea> tareas = tareaRepository.findBySolucion(solucion);

		Map<String, Long> porEstado = new LinkedHashMap<>();
		faseRepository.findAllByOrderByOrdenAsc().forEach(f -> porEstado.put(f.getNombre(), 0L));

		Map<String, Long> porPrioridad = new LinkedHashMap<>();
		porPrioridad.put(PrioridadTarea.ALTA.name(), 0L);
		porPrioridad.put(PrioridadTarea.MEDIA.name(), 0L);
		porPrioridad.put(PrioridadTarea.BAJA.name(), 0L);

		long finalizadas = 0, actualizadas = 0, creadas = 0, sinMovimiento = 0;

		for (Tarea t : tareas) {
			String fase = t.getFaseActual() != null ? t.getFaseActual().getNombre() : "SIN FASE";
			porEstado.merge(fase, 1L, Long::sum);
			porPrioridad.merge(t.getPrioridad().name(), 1L, Long::sum);

			List<Seguimiento> segs = t.getSeguimientos(); // ordenados por fechaEntrada DESC
			if (segs.isEmpty()) {
				continue;
			}
			LocalDateTime ultimo = segs.get(0).getFechaEntrada();
			LocalDateTime primero = segs.get(segs.size() - 1).getFechaEntrada();
			boolean enFinal = FASE_FINAL.equalsIgnoreCase(fase);

			if (!ultimo.isBefore(limite)) {
				actualizadas++;
				if (enFinal) {
					finalizadas++;
				}
			} else if (!enFinal) {
				sinMovimiento++; 
			}
			if (!primero.isBefore(limite)) {
				creadas++;
			}
		}

		List<CargaMiembro> carga = usuarioRepository.findByEquipoOrderByNombreAsc(solucion.getEquipo()).stream()
				.map(u -> cargaDe(u, tareas)).toList();

		List<Actividad> actividad = seguimientoRepository.findTop10ByTarea_SolucionOrderByFechaEntradaDesc(solucion)
				.stream()
				.map(s -> new Actividad(
						s.getTarea().getId(),
						s.getTarea().getTitulo(),
						s.getFase().getNombre(),
						s.getFechaEntrada(),
						s.getNotaBloqueo(),
						s.getTarea().getResponsable().getNombre(),
						s.getTarea().getResponsable().getAvatarUrl()))
				.toList();

		return new ResumenTableroDTO(dias, tareas.size(), finalizadas, actualizadas, creadas, sinMovimiento,
				porEstado, porPrioridad, carga, actividad);
	}

	private CargaMiembro cargaDe(Usuario u, List<Tarea> tareas) {
		List<Tarea> suyas = tareas.stream()
				.filter(t -> t.getResponsable().getId().equals(u.getId()))
				.toList();
		long fin = suyas.stream()
				.filter(t -> t.getFaseActual() != null && FASE_FINAL.equalsIgnoreCase(t.getFaseActual().getNombre()))
				.count();
		return new CargaMiembro(u.getNombre(), u.getAvatarUrl(), suyas.size(), fin);
	}
}
