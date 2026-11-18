package com.gambaos.dto.request;

import com.gambaos.domain.enums.PrioridadTarea;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TareaCreacionDTO(
		
		@NotNull(message = "El ID del equipo es obligatorio") Long equipoId,
        @NotNull(message = "El ID del reto es obligatorio") Long retoId,
		@NotBlank @Size(max = 150) String titulo,
        String descripcion,
        @NotNull PrioridadTarea prioridad,
        @NotNull Long responsableId) {
}
