package com.gambaos.mapper;

import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.dto.response.TareaKanbanDTO;

public class TareaMapper {

	private TareaMapper() {
	}

	public static Tarea toEntity(TareaCreacionDTO dto, Solucion solucion, Usuario creador, Usuario responsable) {
		if (dto == null) {
			return null;
		}
		Tarea tarea = new Tarea();
		tarea.setTitulo(dto.titulo());
		tarea.setDescripcion(dto.descripcion());
		tarea.setPrioridad(dto.prioridad());
		tarea.setSolucion(solucion);
		tarea.setCreador(creador);
		tarea.setResponsable(responsable);
		return tarea;
	}

	public static TareaKanbanDTO toKanbanDTO(Tarea tarea) {
		if (tarea == null) {
			return null;
		}
		String fase = tarea.getFaseActual() != null ? tarea.getFaseActual().getNombre() : null;

		return new TareaKanbanDTO(
				tarea.getId(),
				tarea.getTitulo(),
				tarea.getDescripcion(),
				tarea.getPrioridad(),
				fase,
				tarea.getNotaActual(),
				UsuarioMapper.toPublicoDTO(tarea.getResponsable()),
				UsuarioMapper.toPublicoDTO(tarea.getCreador())
		);
	}
}