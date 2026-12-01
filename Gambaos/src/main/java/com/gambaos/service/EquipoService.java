package com.gambaos.service;

import java.security.SecureRandom;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Reto;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.exception.OperacionNoPermitidaException;
import com.gambaos.exception.RecursoNoEncontradoException;
import com.gambaos.exception.ReglaNegocioException;
import com.gambaos.repository.EquipoRepository;
import com.gambaos.repository.RetoRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.TareaRepository;
import com.gambaos.repository.UsuarioRepository;

@Service
public class EquipoService {

    private static final String PREFIJO_CODIGO = "GMB-";
    private static final String RETO_POR_DEFECTO = "Reto 03: Mapeando el Caos";
    private static final int MAX_INTENTOS_CODIGO = 20;
    private static final Pattern PATRON_GITHUB_URL = Pattern.compile(
            "^https://(www\\.)?github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+/?(\\.git)?$");

    private final SecureRandom secureRandom = new SecureRandom();
    private final EquipoRepository equipoRepository;
    private final RetoRepository retoRepository;
    private final SolucionRepository solucionRepository;
    private final UsuarioRepository usuarioRepository;
    private final TareaRepository tareaRepository;

    public EquipoService(EquipoRepository equipoRepository,
                         RetoRepository retoRepository,
                         SolucionRepository solucionRepository,
                         UsuarioRepository usuarioRepository,
                         TareaRepository tareaRepository) {
        this.equipoRepository = equipoRepository;
        this.retoRepository = retoRepository;
        this.solucionRepository = solucionRepository;
        this.usuarioRepository = usuarioRepository;
        this.tareaRepository = tareaRepository;
    }

    @Transactional
    public Equipo crearEquipoConTablero(String nombreEquipo, String repositorioUrl, Usuario usuarioEnSesion) {
        String tituloDefecto = retoRepository.findFirstByOrderByIdAsc()
                .map(Reto::getTitulo)
                .orElse(RETO_POR_DEFECTO);
        return crearEquipoConTablero(nombreEquipo, repositorioUrl, tituloDefecto, usuarioEnSesion);
    }

    @Transactional
    public Equipo crearEquipoConTablero(String nombreEquipo,
                                        String repositorioUrl,
                                        String tituloReto,
                                        Usuario usuarioEnSesion) {
        Usuario alumno = obtenerAlumnoSinEquipo(usuarioEnSesion);

        if (nombreEquipo == null || nombreEquipo.isBlank()) {
            throw new ReglaNegocioException("El nombre del equipo es obligatorio.");
        }
        String nombreLimpio = nombreEquipo.trim();
        if (nombreLimpio.length() > 100) {
            throw new ReglaNegocioException("El nombre del equipo no puede superar los 100 caracteres.");
        }
        if (equipoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new ReglaNegocioException("Ya existe un equipo con el nombre '" + nombreLimpio + "'.");
        }

        if (tituloReto == null || tituloReto.isBlank()) {
            throw new ReglaNegocioException("El nombre del reto asignado es obligatorio.");
        }
        String retoLimpio = tituloReto.trim();
        if (retoLimpio.length() > 150) {
            throw new ReglaNegocioException("El nombre del reto no puede superar los 150 caracteres.");
        }

        if (repositorioUrl == null || repositorioUrl.isBlank()) {
            throw new ReglaNegocioException("La URL del repositorio GitHub es obligatoria.");
        }
        String repoLimpio = repositorioUrl.trim();
        if (repoLimpio.length() > 255 || !PATRON_GITHUB_URL.matcher(repoLimpio).matches()) {
            throw new ReglaNegocioException(
                    "Introduce una URL válida de GitHub (ej. https://github.com/usuario/repositorio).");
        }

        Reto retoAsignado = retoRepository.findByTituloIgnoreCase(retoLimpio)
                .orElseGet(() -> retoRepository.save(
                        new Reto(retoLimpio, "Reto registrado por el equipo " + nombreLimpio)));

        String codigoUnico = generarCodigoInvitacionUnico();
        Equipo nuevoEquipo = equipoRepository.saveAndFlush(new Equipo(nombreLimpio, codigoUnico));

        solucionRepository.save(new Solucion(nuevoEquipo, retoAsignado, repoLimpio));

        alumno.setEquipo(nuevoEquipo);
        usuarioRepository.save(alumno);

        return nuevoEquipo;
    }

    @Transactional
    public Equipo unirseAEquipoPorCodigo(String codigoInvitacion, Usuario usuarioEnSesion) {
        Usuario alumno = obtenerAlumnoSinEquipo(usuarioEnSesion);

        if (codigoInvitacion == null || codigoInvitacion.isBlank()) {
            throw new ReglaNegocioException("Debes introducir un código de invitación.");
        }

        String codigoNormalizado = codigoInvitacion.trim().toUpperCase();
        Equipo equipo = equipoRepository.findByCodigoInvitacionIgnoreCase(codigoNormalizado)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún equipo con el código '" + codigoNormalizado + "'."));

        alumno.setEquipo(equipo);
        usuarioRepository.save(alumno);

        if (solucionRepository.findByEquipo(equipo).isEmpty()) {
            Reto retoFallback = retoRepository.findFirstByOrderByIdAsc()
                    .orElseGet(() -> retoRepository.save(
                            new Reto(RETO_POR_DEFECTO, "Tablero de proyecto ETHAZI")));
            solucionRepository.save(new Solucion(equipo, retoFallback, null));
        }

        return equipo;
    }

    @Transactional
    public void salirOEliminarEquipo(Usuario usuarioEnSesion) {
        if (usuarioEnSesion == null || usuarioEnSesion.getRol() != RolUsuario.ALUMNO) {
            throw new OperacionNoPermitidaException("Solo los alumnos pueden salir o eliminar su equipo.");
        }

        Usuario gestionado = usuarioRepository.findById(usuarioEnSesion.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));

        Equipo equipo = gestionado.getEquipo();
        if (equipo == null) {
            throw new ReglaNegocioException("No perteneces a ningún equipo actualmente.");
        }

        gestionado.setEquipo(null);
        usuarioRepository.saveAndFlush(gestionado);

        List<Usuario> restantes = usuarioRepository.findByEquipo(equipo);
        if (restantes.isEmpty()) {
            List<Solucion> soluciones = solucionRepository.findByEquipo(equipo);
            for (Solucion sol : soluciones) {
                List<Tarea> tareas = tareaRepository.findBySolucion(sol);
                if (!tareas.isEmpty()) {
                    tareaRepository.deleteAll(tareas);
                    tareaRepository.flush();
                }
            }
            if (!soluciones.isEmpty()) {
                solucionRepository.deleteAll(soluciones);
                solucionRepository.flush();
            }
            equipoRepository.delete(equipo);
        }
    }

    private Usuario obtenerAlumnoSinEquipo(Usuario usuarioEnSesion) {
        if (usuarioEnSesion == null || usuarioEnSesion.getRol() != RolUsuario.ALUMNO) {
            throw new OperacionNoPermitidaException("Solo los alumnos pueden crear o unirse a un equipo.");
        }

        Usuario gestionado = usuarioRepository.findById(usuarioEnSesion.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));

        if (gestionado.getEquipo() != null) {
            throw new ReglaNegocioException("Ya perteneces al equipo '" + gestionado.getEquipo().getNombre() + "'.");
        }

        return gestionado;
    }

    private String generarCodigoInvitacionUnico() {
        for (int i = 0; i < MAX_INTENTOS_CODIGO; i++) {
            int numero = 1000 + secureRandom.nextInt(9000);
            String candidato = PREFIJO_CODIGO + numero;
            if (!equipoRepository.existsByCodigoInvitacionIgnoreCase(candidato)) {
                return candidato;
            }
        }
        throw new IllegalStateException("No se pudo generar un código de invitación único.");
    }
}