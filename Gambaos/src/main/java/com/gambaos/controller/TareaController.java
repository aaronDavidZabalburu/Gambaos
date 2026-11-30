package com.gambaos.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.dto.request.TareaMovimientoDTO;
import com.gambaos.exception.GambaosException;
import com.gambaos.exception.OperacionNoPermitidaException;
import com.gambaos.exception.RecursoNoEncontradoException;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.UsuarioRepository;
import com.gambaos.service.TableroService;
import com.gambaos.service.TareaSeguimientoService;

@Controller
@RequestMapping("/tareas")
public class TareaController {

    private final TableroService tableroService;
    private final TareaSeguimientoService tareaSeguimientoService;
    private final UsuarioRepository usuarioRepository;
    private final SolucionRepository solucionRepository;
    private final FaseRepository faseRepository;

    public TareaController(TableroService tableroService,
                           TareaSeguimientoService tareaSeguimientoService,
                           UsuarioRepository usuarioRepository,
                           SolucionRepository solucionRepository,
                           FaseRepository faseRepository) {
        this.tableroService = tableroService;
        this.tareaSeguimientoService = tareaSeguimientoService;
        this.usuarioRepository = usuarioRepository;
        this.solucionRepository = solucionRepository;
        this.faseRepository = faseRepository;
    }

    @GetMapping("/{id}/historial")
    @ResponseBody
    public ResponseEntity<?> obtenerHistorial(
            @PathVariable Long id,
            @AuthenticationPrincipal OAuth2User principal) {
        try {
            Usuario usuarioEnSesion = obtenerUsuarioAutenticado(principal);
            return ResponseEntity.ok(tareaSeguimientoService.historialDeTarea(id, usuarioEnSesion));
        } catch (OperacionNoPermitidaException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("ok", false, "error", e.getMessage()));
        } catch (GambaosException e) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("ok", false, "error", "Error al cargar el historial."));
        }
    }

    @PostMapping("/guardar")
    public String guardarTarea(
            @AuthenticationPrincipal OAuth2User principal,
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) Long equipoId,
            @RequestParam(required = false) Long retoId,
            @RequestParam String titulo,
            @RequestParam(required = false) String descripcion,
            @RequestParam String prioridad,
            @RequestParam(required = false) Long responsableId,
            @RequestParam(defaultValue = "PENDIENTE") String fase,
            @RequestParam(required = false) String notaTecnica,
            RedirectAttributes atts) {

        try {
            Usuario usuarioEnSesion = obtenerUsuarioAutenticado(principal);
            validarNoEsProfesor(usuarioEnSesion);

            PrioridadTarea prioridadEnum = parsearPrioridad(prioridad);

            Long faseDestinoId = faseRepository.findByNombreIgnoreCase(fase.trim())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Fase no encontrada: " + fase))
                    .getId();

            if (id == null || id == 0) {
                Equipo equipoDestino = resolverEquipoAlumno(usuarioEnSesion);
                Solucion solucion = resolverSolucion(equipoDestino, retoId);
                Long idRespFinal = (responsableId != null) ? responsableId : usuarioEnSesion.getId();

                TareaCreacionDTO creacionDTO = new TareaCreacionDTO(
                        solucion.getId().getIdEquipo(),
                        solucion.getId().getIdReto(),
                        titulo.trim(),
                        descripcion,
                        prioridadEnum,
                        idRespFinal
                );

                tableroService.crearTarea(creacionDTO, usuarioEnSesion.getEmail(), faseDestinoId, notaTecnica);
                atts.addFlashAttribute("mensaje", "Tarea creada correctamente.");
            } else {
                tableroService.editarTarea(
                        id,
                        titulo,
                        descripcion,
                        prioridadEnum,
                        responsableId,
                        faseDestinoId,
                        notaTecnica,
                        usuarioEnSesion
                );
                atts.addFlashAttribute("mensaje", "Tarea actualizada correctamente.");
            }
        } catch (GambaosException e) {
            atts.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            atts.addFlashAttribute("error", "Error interno al procesar la tarea: " + e.getMessage());
        }

        return construirRedireccionTablero(equipoId, retoId);
    }

    @PostMapping("/{id}/eliminar")
    public String eliminarTarea(
            @PathVariable Long id,
            @RequestParam(required = false) Long equipoId,
            @RequestParam(required = false) Long retoId,
            @AuthenticationPrincipal OAuth2User principal,
            RedirectAttributes atts) {
        try {
            Usuario usuarioEnSesion = obtenerUsuarioAutenticado(principal);
            validarNoEsProfesor(usuarioEnSesion);
            tableroService.eliminarTarea(id, usuarioEnSesion);
            atts.addFlashAttribute("mensaje", "Tarea eliminada correctamente.");
        } catch (GambaosException e) {
            atts.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            atts.addFlashAttribute("error", "Error al intentar eliminar la tarea.");
        }

        return construirRedireccionTablero(equipoId, retoId);
    }

    @PostMapping("/{id}/mover")
    @ResponseBody
    public ResponseEntity<?> moverTareaAjax(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload,
            @AuthenticationPrincipal OAuth2User principal) {
        try {
            Usuario usuarioEnSesion = obtenerUsuarioAutenticado(principal);
            validarNoEsProfesor(usuarioEnSesion);

            String nombreFase = payload.get("fase");
            String notaTecnica = payload.get("notaTecnica");

            Long faseDestinoId = faseRepository.findByNombreIgnoreCase(nombreFase.trim())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Fase no encontrada"))
                    .getId();

            tableroService.moverTarea(new TareaMovimientoDTO(id, faseDestinoId, notaTecnica), usuarioEnSesion);

            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "mensaje", "Servidor Sincronizado"
            ));
        } catch (OperacionNoPermitidaException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("ok", false, "error", e.getMessage()));
        } catch (GambaosException e) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("ok", false, "error", "Error al mover la tarea"));
        }
    }

    private Usuario obtenerUsuarioAutenticado(OAuth2User principal) {
        String email = principal.getAttribute("email");
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
    }

    private void validarNoEsProfesor(Usuario usuario) {
        if (usuario.getRol() == RolUsuario.PROFESOR) {
            throw new OperacionNoPermitidaException(
                    "El perfil docente tiene acceso de solo lectura sobre los tableros.");
        }
    }

    private Equipo resolverEquipoAlumno(Usuario usuario) {
        if (usuario.getEquipo() == null) {
            throw new RecursoNoEncontradoException("El usuario no pertenece a ningún equipo.");
        }
        return usuario.getEquipo();
    }

    private Solucion resolverSolucion(Equipo equipo, Long retoId) {
        var soluciones = solucionRepository.findByEquipo(equipo);
        if (soluciones.isEmpty()) {
            throw new RecursoNoEncontradoException("El equipo no tiene retos asignados.");
        }
        if (retoId != null) {
            return soluciones.stream()
                    .filter(s -> s.getReto().getId().equals(retoId))
                    .findFirst()
                    .orElseThrow(() -> new RecursoNoEncontradoException("Reto no encontrado para este equipo."));
        }
        return soluciones.get(0);
    }

    private PrioridadTarea parsearPrioridad(String prioridad) {
        String normalizada = prioridad.trim().toUpperCase().replace(" ", "_");
        return PrioridadTarea.valueOf(normalizada);
    }

    private String construirRedireccionTablero(Long equipoId, Long retoId) {
        StringBuilder url = new StringBuilder("redirect:/tablero");
        if (equipoId != null || retoId != null) {
            url.append("?");
            if (equipoId != null) {
                url.append("equipoId=").append(equipoId);
            }
            if (retoId != null) {
                if (equipoId != null) url.append("&");
                url.append("retoId=").append(retoId);
            }
        }
        return url.toString();
    }
}