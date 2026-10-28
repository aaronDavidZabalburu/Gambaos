package com.gambaos.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.mapper.TareaMapper;
import com.gambaos.service.TableroService;

import java.util.List;

@Controller
@RequestMapping("/tableros")
public class TableroController {
	private final TableroService tableroService;

    public TableroController(TableroService tableroService) {
        this.tableroService = tableroService;
    }

    @GetMapping("/{id}")
    public String verTablero(@PathVariable Long id, Model model) {
        model.addAttribute("tablero", tableroService.obtenerTableroDTO(id));
        return "tablero/ver";
    }

    @GetMapping("/equipo/{equipoId}")
    public String verTableroEquipo(@PathVariable Long equipoId, Model model) {
        model.addAttribute("tableros", tableroService.obtenerTablerosPorEquipo(equipoId));
        return "tablero/equipo";
    }
}
