package com.gambaos.mapper;

import com.gambaos.domain.Seguimiento;
import com.gambaos.dto.response.SeguimientoDTO;

public class SeguimientoMapper {

    private SeguimientoMapper() {}

    public static SeguimientoDTO toDto(Seguimiento s) {
        if (s == null) {
            return null;
        }
        return new SeguimientoDTO(
                s.getId(),
                s.getFase().getNombre(),
                s.getFechaEntrada(),
                s.getNotaBloqueo());
    }
}