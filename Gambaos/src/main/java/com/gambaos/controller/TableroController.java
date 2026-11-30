package com.gambaos.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.dto.response.TareaKanbanDTO;
import com.gambaos.exception.OperacionNoPermitidaException;
import com.gambaos.exception.RecursoNoEncontradoException;
import com.gambaos.mapper.TareaMapper;
import com.gambaos.repository.EquipoRepository;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.TareaRepository;
import com.gambaos.repository.UsuarioRepository;
import com.gambaos.service.AutorizacionService;

@Controller
public class TableroController {

	private final UsuarioRepository usuarioRepository;
	private final TareaRepository tareaRepository;
	private final SolucionRepository solucionRepository;
	private final AutorizacionService autorizacionService;
	private final EquipoRepository equipoRepository;
	private final FaseRepository faseRepository;

	public TableroController(UsuarioRepository usuarioRepository, TareaRepository tareaRepository,
			SolucionRepository solucionRepository, AutorizacionService autorizacionService,
			EquipoRepository equipoRepository, FaseRepository faseRepository) {
		this.usuarioRepository = usuarioRepository;
		this.tareaRepository = tareaRepository;
		this.solucionRepository = solucionRepository;
		this.autorizacionService = autorizacionService;
		this.equipoRepository = equipoRepository;
		this.faseRepository = faseRepository;
	}

	@GetMapping("/")
	public String redireccionarInicio() {
		return "redirect:/tablero";
	}

	@GetMapping("/tablero")
	public String mostrarTablero(@AuthenticationPrincipal OAuth2User principal,
			@RequestParam(required = false) Long equipoId,
			@RequestParam(required = false) Long retoId,
			Model model) {

		Usuario usuario = obtenerUsuarioAutenticado(principal);
		Equipo equipo;

		if (usuario.getRol() == RolUsuario.PROFESOR) {
			if (equipoId == null) {
				return "redirect:/profesor/tableros";
			}
			equipo = equipoRepository.findById(equipoId)
					.orElseThrow(() -> new RecursoNoEncontradoException("Equipo no encontrado"));
			model.addAttribute("equipos", equipoRepository.findAll());
		} else {
			if (usuario.getEquipo() == null) {
				model.addAttribute("usuario", usuario);
				return "sin-equipo";
			}
			if (equipoId != null && !autorizacionService.puedeVerTablero(usuario.getId(), equipoId)) {
				throw new OperacionNoPermitidaException("No tienes permiso para ver el tablero de otro equipo.");
			}
			equipo = usuario.getEquipo();
		}

		List<Solucion> soluciones = solucionRepository.findByEquipo(equipo);
		if (soluciones.isEmpty()) {
			throw new RecursoNoEncontradoException("El equipo no tiene tableros (retos) activos.");
		}

		// Permite seleccionar un reto concreto si viene retoId; si no, carga el primero activo
		Solucion tableroActivo = (retoId != null)
				? soluciones.stream()
						.filter(s -> s.getReto().getId().equals(retoId))
						.findFirst()
						.orElseThrow(() -> new RecursoNoEncontradoException("Reto no encontrado para este equipo."))
				: soluciones.get(0);

		List<TareaKanbanDTO> tareas = tareaRepository.findBySolucion(tableroActivo).stream()
				.map(TareaMapper::toKanbanDTO)
				.toList();

		List<Usuario> miembros = usuarioRepository.findByEquipo(equipo);

		model.addAttribute("tareas", tareas);
		model.addAttribute("fases", faseRepository.findAllByOrderByOrdenAsc());
		model.addAttribute("solucionActiva", tableroActivo);
		model.addAttribute("soluciones", soluciones);
		model.addAttribute("usuarios", miembros);
		model.addAttribute("usuario", usuario);
		model.addAttribute("equipo", equipo);

		return "tablero";
	}

	@GetMapping("/profesor/tableros")
	public String listarTablerosProfesor(@AuthenticationPrincipal OAuth2User principal, Model model) {
		Usuario usuario = obtenerUsuarioAutenticado(principal);

		if (usuario.getRol() != RolUsuario.PROFESOR) {
			throw new OperacionNoPermitidaException("Acceso exclusivo para profesores.");
		}

		model.addAttribute("soluciones", solucionRepository.findAll());
		model.addAttribute("usuario", usuario);

		return "profesor-tableros";
	}

	private Usuario obtenerUsuarioAutenticado(OAuth2User principal) {
		String email = principal.getAttribute("email");
		return usuarioRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new IllegalStateException("Usuario no encontrado en base de datos"));
	}
}

