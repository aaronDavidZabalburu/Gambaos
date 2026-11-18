package com.gambaos.dto.response;

import java.time.LocalDateTime;

import com.gambaos.domain.Fase;

public record SeguimientoDTO(
		
		Long id,
		String fase,
		LocalDateTime fechaEntrada) {
}
