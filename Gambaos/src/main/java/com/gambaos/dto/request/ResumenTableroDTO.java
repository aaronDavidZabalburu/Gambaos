package com.gambaos.dto.request;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ResumenTableroDTO( 
    int dias,
    long total,
    long finalizadas,
    long actualizadas,
    long creadas,
    long sinMovimiento,
    Map<String, Long> porEstado,
    Map<String, Long> porPrioridad,
    List<CargaMiembro> carga,
    List<Actividad> actividad) {

public record CargaMiembro(String nombre, String avatarUrl, long asignadas, long finalizadas) {
}

public record Actividad(Long tareaId, String titulo, String fase, LocalDateTime fecha,
        String nota, String responsable, String avatarUrl) {
}

    }
    
