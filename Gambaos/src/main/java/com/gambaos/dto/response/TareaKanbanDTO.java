package com.gambaos.dto.response;

import com.gambaos.domain.enums.PrioridadTarea;

public record TareaKanbanDTO(Long id,
        String titulo,
        String descripcion,
        PrioridadTarea prioridad,
        String fase,
        UsuarioPublicoDTO responsable,
        UsuarioPublicoDTO creador) {
}
