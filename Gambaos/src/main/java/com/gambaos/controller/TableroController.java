package com.gambaos.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.gambaos.domain.Usuario;
import com.gambaos.dto.response.TareaKanbanDTO;
import com.gambaos.repository.UsuarioRepository;
import com.gambaos.service.TableroService;

@Controller
public class TableroController {
	
	private final UsuarioRepository usuarioRepository;
    private final TableroService tableroService;

    public TableroController(TableroService tableroService, UsuarioRepository usuarioRepository) {
        this.tableroService = tableroService;
        this.usuarioRepository = usuarioRepository;
    }
    
    
    @GetMapping("/tablero")
    public String mostrarTablero(@AuthenticationPrincipal OAuth2User principal, Model model) {
        
        String email = principal.getAttribute("email");
        
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));

        if (usuario.getEquipo() == null) {
            model.addAttribute("usuario", usuario);
            return "sin-equipo"; 
        }

        Map<String, List<TareaKanbanDTO>> columnas = tableroService.obtenerColumnasDelEquipo(usuario.getEquipo().getId());

        model.addAttribute("columnas", columnas);
        model.addAttribute("usuario", usuario);
        model.addAttribute("equipo", usuario.getEquipo());

        return "tablero"; 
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
