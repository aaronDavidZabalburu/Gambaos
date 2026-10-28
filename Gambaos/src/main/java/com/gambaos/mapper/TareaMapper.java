package com.gambaos.mapper;

import com.gambaos.domain.Tarea;
import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.dto.response.TareaKanbanDTO;

public class TareaMapper {
	
	private TareaMapper() {}

	public static Tarea toEntity(TareaCreacionDTO dto, Columna columna, Usuario asignado) {
        if (dto == null) {
            return null;
        }
        Tarea tarea = new Tarea();
        tarea.setTitulo(dto.titulo());
        tarea.setDescripcion(dto.descripcion());
        tarea.setColumna(columna);
        tarea.setAsignado(asignado);
        return tarea;
    }

	public static TareaKanbanDTO toKanbanDTO(Tarea tarea) {
        if (tarea == null) {
            return null;
        }
        return new TareaKanbanDTO(
            tarea.getId(),
            tarea.getTitulo(),
            tarea.getDescripcion(),
            tarea.getPosicion(),
            UsuarioMapper.toPublicoDTO(tarea.getAsignado())
        );
    }
	
}
