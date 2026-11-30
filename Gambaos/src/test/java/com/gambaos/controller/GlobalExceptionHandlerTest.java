package com.gambaos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.gambaos.exception.GambaosException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @ResponseStatus(HttpStatus.NOT_FOUND)
    static class ExcepcionNoEncontrado extends GambaosException {
        public ExcepcionNoEncontrado(String mensaje) {
            super(mensaje);
        }
    }

    static class ExcepcionSinStatus extends GambaosException {
        public ExcepcionSinStatus(String mensaje) {
            super(mensaje);
        }
    }

    @Test
    void manejarExcepcionesDeNegocio_ConResponseStatus_DevuelveCodigoDeAnotacion() {
        ExcepcionNoEncontrado excepcion = new ExcepcionNoEncontrado("Elemento no encontrado");

        ResponseEntity<String> respuesta = handler.manejarExcepcionesDeNegocio(excepcion);

        assertEquals(404, respuesta.getStatusCode().value());
        assertEquals("Elemento no encontrado", respuesta.getBody());
    }

    @Test
    void manejarExcepcionesDeNegocio_SinResponseStatus_Devuelve400PorDefecto() {
        ExcepcionSinStatus excepcion = new ExcepcionSinStatus("Error de validación");

        ResponseEntity<String> respuesta = handler.manejarExcepcionesDeNegocio(excepcion);

        assertEquals(400, respuesta.getStatusCode().value());
        assertEquals("Error de validación", respuesta.getBody());
    }
}