package com.gambaos.dto.response;

import java.util.List;

public record TareaKanbanDTO(Long id,
        String titulo,
        String descripcion,
        Integer posicion,
        UsuarioPublicoDTO asignado) {
}
