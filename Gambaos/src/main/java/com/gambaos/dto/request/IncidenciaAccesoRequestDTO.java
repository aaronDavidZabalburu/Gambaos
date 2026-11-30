package com.gambaos.dto.request;

public record IncidenciaAccesoRequestDTO(
		String referencia,
        String nombre,
        String email,
        String motivo,
        String mensaje,
        String fecha,
        String plataforma
		) {

}
