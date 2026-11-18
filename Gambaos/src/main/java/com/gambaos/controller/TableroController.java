package com.gambaos.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Usuario;
import com.gambaos.dto.response.TareaKanbanDTO;
import com.gambaos.mapper.TareaMapper;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.TareaRepository;
import com.gambaos.repository.UsuarioRepository;

@Controller
public class TableroController {

    private final UsuarioRepository usuarioRepository;
    private final TareaRepository tareaRepository;
    private final SolucionRepository solucionRepository;

    public TableroController(UsuarioRepository usuarioRepository, 
                             TareaRepository tareaRepository, 
                             SolucionRepository solucionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.tareaRepository = tareaRepository;
        this.solucionRepository = solucionRepository;
    }

    @GetMapping("/")
    public String redireccionarInicio() {
        return "redirect:/tablero";
    }
    
    @GetMapping("/tablero")
    public String mostrarTablero(@AuthenticationPrincipal OAuth2User principal, Model model) {
        String email = principal.getAttribute("email");
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));

        Equipo equipo = usuario.getEquipo();
        if (equipo == null) {
            model.addAttribute("usuario", usuario);
            return "sin-equipo"; 
        }

        // Asumimos que el equipo tiene al menos un reto asignado en la tabla de soluciones
        List<Solucion> soluciones = solucionRepository.findByEquipo(equipo);
        if (soluciones.isEmpty()) {
            throw new IllegalStateException("El equipo no tiene tableros (retos) activos.");
        }
        Solucion tableroActivo = soluciones.get(0);

        // 1. Inyectamos la lista plana de tareas (El HTML se encarga de agruparlas por columna)
        List<TareaKanbanDTO> tareas = tareaRepository.findBySolucion(tableroActivo).stream()
                .map(TareaMapper::toKanbanDTO)
                .toList();

        // 2. Inyectamos la lista de usuarios del equipo para el <select> del Modal
        List<Usuario> miembros = usuarioRepository.findByEquipo(equipo);

        model.addAttribute("tareas", tareas);
        model.addAttribute("usuarios", miembros);
        model.addAttribute("usuario", usuario);
        model.addAttribute("equipo", equipo);

        return "tablero"; 
    }
}