package com.gambaos.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.gambaos.domain.Fase;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.RetoRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.TareaRepository;
import com.gambaos.repository.UsuarioRepository;

@Controller
public class PerfilController {

    private final UsuarioRepository usuarioRepository;
    private final TareaRepository tareaRepository;
    private final FaseRepository faseRepository;
    private final SolucionRepository solucionRepository;
    private final RetoRepository retoRepository;

    public PerfilController(UsuarioRepository usuarioRepository,
                            TareaRepository tareaRepository,
                            FaseRepository faseRepository,
                            SolucionRepository solucionRepository,
                            RetoRepository retoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.tareaRepository = tareaRepository;
        this.faseRepository = faseRepository;
        this.solucionRepository = solucionRepository;
        this.retoRepository = retoRepository;
    }

    @GetMapping("/perfil")
    public String mostrarPerfil(@AuthenticationPrincipal OAuth2User principal, Model model) {
        String email = principal.getAttribute("email");
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado en base de datos"));

        List<Tarea> tareasEntidad = tareaRepository.findByResponsableConDetalle(usuario);
        List<TareaPerfilView> tareas = tareasEntidad.stream()
                .map(this::mapearTareaPerfil)
                .toList();

        long totalTareas = tareas.size();
        long pendientes = tareas.stream().filter(t -> "PENDIENTE".equals(t.estadoClave())).count();
        long enCurso = tareas.stream().filter(t -> "EN_CURSO".equals(t.estadoClave())).count();
        long enRevision = tareas.stream().filter(t -> "EN_REVISION".equals(t.estadoClave())).count();
        long finalizadas = tareas.stream().filter(t -> "FINALIZADA".equals(t.estadoClave())).count();

        int porcentajeFinalizadas = totalTareas > 0
                ? (int) Math.round((finalizadas * 100.0) / totalTareas)
                : 0;

        String handle = (usuario.getEmail() != null && usuario.getEmail().contains("@"))
                ? usuario.getEmail().substring(0, usuario.getEmail().indexOf('@'))
                : "usuario";

        String nombreEquipo = (usuario.getEquipo() != null)
                ? usuario.getEquipo().getNombre()
                : (usuario.getRol() == RolUsuario.PROFESOR ? "Equipo Docente · Zabalburu" : "Sin equipo asignado");

        Solucion solucionActiva = null;
        String retoActivo = (usuario.getEquipo() != null || usuario.getRol() == RolUsuario.PROFESOR)
                ? "Reto ETHAZI · 2º DAW"
                : "Sin reto activo";

        if (usuario.getEquipo() != null) {
            List<Solucion> soluciones = solucionRepository.findByEquipo(usuario.getEquipo());
            if (!soluciones.isEmpty()) {
                solucionActiva = soluciones.get(0);
                if (solucionActiva.getReto() != null) {
                    retoActivo = solucionActiva.getReto().getTitulo();
                }
            }
        }

        model.addAttribute("paginaActiva", "perfil");
        model.addAttribute("usuario", usuario);
        model.addAttribute("handle", handle);
        model.addAttribute("nombreEquipo", nombreEquipo);
        model.addAttribute("retoActivo", retoActivo);
        model.addAttribute("solucionActiva", solucionActiva);
        model.addAttribute("retos", retoRepository.findAll());
        model.addAttribute("tareas", tareas);
        model.addAttribute("fases", faseRepository.findAllByOrderByOrdenAsc());

        model.addAttribute("totalTareas", totalTareas);
        model.addAttribute("pendientes", pendientes);
        model.addAttribute("enCurso", enCurso);
        model.addAttribute("enRevision", enRevision);
        model.addAttribute("finalizadas", finalizadas);
        model.addAttribute("porcentajeFinalizadas", porcentajeFinalizadas);

        model.addAttribute("miembrosEquipo",
                usuario.getEquipo() != null
                        ? usuarioRepository.findByEquipoOrderByNombreAsc(usuario.getEquipo())
                        : List.of());

        return "perfil";
    }

    private TareaPerfilView mapearTareaPerfil(Tarea tarea) {
        Fase fase = tarea.getFaseActual();
        String faseNombre = (fase != null && fase.getNombre() != null) ? fase.getNombre() : "Pendiente";
        String estadoClave = clasificarEstado(fase);

        LocalDateTime fechaUltimoMovimiento = (tarea.getSeguimientos() != null && !tarea.getSeguimientos().isEmpty())
                ? tarea.getSeguimientos().get(0).getFechaEntrada()
                : null;

        Long equipoId = (tarea.getSolucion() != null && tarea.getSolucion().getEquipo() != null)
                ? tarea.getSolucion().getEquipo().getId() : null;
        String equipoNombre = (tarea.getSolucion() != null && tarea.getSolucion().getEquipo() != null)
                ? tarea.getSolucion().getEquipo().getNombre() : "Equipo";

        Long retoId = (tarea.getSolucion() != null && tarea.getSolucion().getReto() != null)
                ? tarea.getSolucion().getReto().getId() : null;
        String retoTitulo = (tarea.getSolucion() != null && tarea.getSolucion().getReto() != null)
                ? tarea.getSolucion().getReto().getTitulo() : "Reto";

        int totalSeguimientos = (tarea.getSeguimientos() != null) ? tarea.getSeguimientos().size() : 0;

        return new TareaPerfilView(
                tarea.getId(),
                tarea.getTitulo(),
                tarea.getDescripcion(),
                tarea.getPrioridad() != null ? tarea.getPrioridad().name() : "MEDIA",
                faseNombre,
                estadoClave,
                fechaUltimoMovimiento,
                equipoId,
                equipoNombre,
                retoId,
                retoTitulo,
                totalSeguimientos
        );
    }

    private String clasificarEstado(Fase fase) {
        if (fase == null) {
            return "PENDIENTE";
        }
        String norm = fase.getNombre() != null ? fase.getNombre().toLowerCase(Locale.ROOT) : "";
        if (norm.contains("finaliz") || norm.contains("hech") || norm.contains("done") || norm.contains("complet")) {
            return "FINALIZADA";
        }
        if (norm.contains("revisi") || norm.contains("test") || norm.contains("qa")) {
            return "EN_REVISION";
        }
        if (norm.contains("curso") || norm.contains("progres") || norm.contains("doing")) {
            return "EN_CURSO";
        }
        if (fase.getOrden() != null) {
            return switch (fase.getOrden()) {
                case 2 -> "EN_CURSO";
                case 3 -> "EN_REVISION";
                default -> fase.getOrden() >= 4 ? "FINALIZADA" : "PENDIENTE";
            };
        }
        return "PENDIENTE";
    }

    public record TareaPerfilView(
            Long id,
            String titulo,
            String descripcion,
            String prioridad,
            String faseNombre,
            String estadoClave,
            LocalDateTime fechaUltimoMovimiento,
            Long equipoId,
            String equipoNombre,
            Long retoId,
            String retoTitulo,
            int totalSeguimientos
    ) {}
}