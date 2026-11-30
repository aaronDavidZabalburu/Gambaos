package com.gambaos.dto.request;

import jakarta.validation.constraints.NotNull;

public record TareaMovimientoDTO(@NotNull Long tareaId,
        @NotNull Long faseDestinoId,
        String notaBloqueo) {
}