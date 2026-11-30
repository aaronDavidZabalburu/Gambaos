package com.gambaos.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.gambaos.exception.GambaosException;

@ControllerAdvice
public class GlobalExceptionHandler {

    
    @ExceptionHandler(GambaosException.class)
    public ResponseEntity<String> manejarExcepcionesDeNegocio(GambaosException ex) {
        
        // Lee la anotación @ResponseStatus de la clase hija para saber qué código HTTP enviar
        ResponseStatus status = ex.getClass().getAnnotation(ResponseStatus.class);
        int statusCode = (status != null) ? status.value().value() : 400;

        return ResponseEntity.status(statusCode).body(ex.getMessage());
    }
}