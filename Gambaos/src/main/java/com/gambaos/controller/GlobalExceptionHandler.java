package com.gambaos.controller;

import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {
	
	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String manejarRecursoNoEncontrado (NoSuchElementException ex, Model model) {
        model.addAttribute("mensaje", "El recurso que buscas no existe.");
        model.addAttribute("titulo", "Recurso no encontrado");
        return "error/404";
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String manejarReglaNegocio(IllegalStateException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        model.addAttribute("titulo", "Error de la solicitud");
        return "error/negocio";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String generica(Exception ex, Model model) {
    	model.addAttribute("tituloError", "Error inesperado"); 
        model.addAttribute("mensaje", "Ha ocurrido un error inesperado. Inténtalo de nuevo.");
        return "error/500";
    }
}
