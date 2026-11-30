package com.gambaos.dto.response;

import java.time.LocalDateTime;

public record SeguimientoDTO(
        Long id,
        String fase,
        LocalDateTime fechaEntrada,
        String notaBloqueo) {
}