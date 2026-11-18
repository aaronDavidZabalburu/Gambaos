package com.gambaos.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;
import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.dto.request.TareaMovimientoDTO;
import com.gambaos.exception.GambaosException;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.UsuarioRepository;
import com.gambaos.service.TableroService;

@Controller
@RequestMapping("/tareas")
public class TareaController {

    private final TableroService tableroService;
    private final UsuarioRepository usuarioRepository;
    private final SolucionRepository solucionRepository;
    private final FaseRepository faseRepository;

    public TareaController(TableroService tableroService, 
                           UsuarioRepository usuarioRepository,
                           SolucionRepository solucionRepository, 
                           FaseRepository faseRepository) {
        this.tableroService = tableroService;
        this.usuarioRepository = usuarioRepository;
        this.solucionRepository = solucionRepository;
        this.faseRepository = faseRepository;
    }

    @PostMapping("/guardar")
    public String guardarTarea(
            @AuthenticationPrincipal OAuth2User principal,
            @RequestParam(required = false) Long id,
            @RequestParam String titulo,
            @RequestParam(required = false) String descripcion,
            @RequestParam String prioridad,
            @RequestParam(required = false) Long responsableId,
            @RequestParam String fase,
            @RequestParam(required = false) String notaTecnica,
            RedirectAttributes atts) {

        try {
            String email = principal.getAttribute("email");
            Usuario usuarioEnSesion = usuarioRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));

            if (id == null || id == 0) {
                // LÓGICA DE CREACIÓN
                Equipo equipo = usuarioEnSesion.getEquipo();
                Solucion solucion = solucionRepository.findByEquipo(equipo).get(0);
                
                // Si no envían responsable, se autoasigna al creador
                Long idRespFinal = (responsableId != null) ? responsableId : usuarioEnSesion.getId();
                
                TareaCreacionDTO creacionDTO = new TareaCreacionDTO(
                        solucion.getId().getIdEquipo(),
                        solucion.getId().getIdReto(),
                        titulo,
                        descripcion,
                        PrioridadTarea.valueOf(prioridad),
                        idRespFinal
                );
                
                tableroService.crearTarea(creacionDTO, email);
                atts.addFlashAttribute("mensaje", "Tarea creada correctamente.");
            } else {
                // LÓGICA DE EDICIÓN / MOVIMIENTO
                Long faseDestinoId = faseRepository.findByNombreIgnoreCase(fase)
                        .orElseThrow(() -> new RuntimeException("Fase no encontrada")).getId();
                        
                TareaMovimientoDTO movDTO = new TareaMovimientoDTO(
                        id,
                        faseDestinoId,
                        notaTecnica
                );
                
                tableroService.moverTarea(movDTO, usuarioEnSesion);
                atts.addFlashAttribute("mensaje", "Tarea actualizada correctamente.");
            }
        } catch (GambaosException e) {
            atts.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            atts.addFlashAttribute("error", "Error interno al procesar la tarea.");
        }

        return "redirect:/tablero";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminarTarea(@PathVariable Long id, @AuthenticationPrincipal OAuth2User principal, RedirectAttributes atts) {
        try {
            String email = principal.getAttribute("email");
            Usuario usuarioEnSesion = usuarioRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));

            tableroService.eliminarTarea(id, usuarioEnSesion);
            atts.addFlashAttribute("mensaje", "Tarea eliminada correctamente.");
        } catch (GambaosException e) {
            atts.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            atts.addFlashAttribute("error", "Error al intentar eliminar la tarea.");
        }
        
        return "redirect:/tablero";
    }
}