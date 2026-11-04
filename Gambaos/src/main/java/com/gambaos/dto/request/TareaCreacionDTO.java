package com.gambaos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TareaCreacionDTO(@NotBlank @Size String titulo, //NotBlank titulo obligatorio, Size el titulo no puede ser mas de 100 caracteres
		@Size String descripcion,
		@NotNull Long columnaId, //Columna inicial
		Long usuarioAsignadoId) {
	
}
