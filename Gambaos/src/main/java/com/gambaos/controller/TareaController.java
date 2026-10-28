package com.gambaos.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.gambaos.domain.Tarea;
import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.dto.request.TareaMovimientoDTO;
import com.gambaos.dto.response.TareaKanbanDTO;
import com.gambaos.mapper.TareaMapper;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/tareas")
public class TareaController {
	private final TareaService tareaService;

    public TareaController(TareaService tareaService) {
        this.tareaService = tareaService;
    }

    @PostMapping
    public String crearTarea(@Valid @ModelAttribute TareaCreacionDTO dto) {//@valid valida un objeto de forma automaticamente
        TareaKanbanDTO tareaCreada = tareaService.crearTarea(dto);
        return "redirect:/tableros/" + tareaCreada.id();
    }

    @PostMapping("/mover")
    @ResponseBody
    public ResponseEntity<TareaKanbanDTO> moverTarea(@Valid @RequestBody TareaMovimientoDTO dto) {
        TareaKanbanDTO tareaActualizada = tareaService.moverTarea(dto);
        return ResponseEntity.ok(tareaActualizada);
    }
}
