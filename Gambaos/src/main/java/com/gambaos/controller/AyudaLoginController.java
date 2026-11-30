package com.gambaos.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gambaos.dto.request.IncidenciaAccesoRequestDTO;
import com.gambaos.service.AyudaLoginService;

@RestController
@RequestMapping("/api/soporte")
public class AyudaLoginController {

    private final AyudaLoginService ayudaLoginService;

    public AyudaLoginController(AyudaLoginService ayudaLoginService) {
        this.ayudaLoginService = ayudaLoginService;
    }

    @PostMapping("/acceso")
    public ResponseEntity enviarIncidencia(@RequestBody IncidenciaAccesoRequestDTO req) {
        System.out.println(">>> Petición recibida en /api/soporte/acceso: " + req);

        if (req.nombre() == null || req.nombre().isBlank()
                || req.email() == null || req.email().isBlank()
                || req.motivo() == null || req.motivo().isBlank()
                || req.mensaje() == null || req.mensaje().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("ok", false, "error", "Todos los campos son obligatorios."));
        }

        try {
            ayudaLoginService.enviarCorreoIncidencia(req);
            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "referencia", req.referencia()
            ));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("ok", false, "error", "No se pudo enviar el correo: " + ex.getMessage()));
        }
    }
}