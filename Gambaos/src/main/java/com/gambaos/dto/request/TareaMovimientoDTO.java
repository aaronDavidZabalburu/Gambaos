package com.gambaos.dto.request;

import jakarta.validation.constraints.NotNull;

public record TareaMovimientoDTO(@NotNull Long tareaId, //id tarea obligatoria
		@NotNull Long columnaDestinoId, //id columna obligatorio
		@NotNull Integer NuevaPosicion) { //posicion obligatoria

}
