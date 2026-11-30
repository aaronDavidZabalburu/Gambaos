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
import com.gambaos.exception.OperacionNoPermitidaException;
import com.gambaos.exception.RecursoNoEncontradoException;
import com.gambaos.repository.EquipoRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.UsuarioRepository;
import com.gambaos.service.AutorizacionService;
import com.gambaos.service.ResumenService;

@Controller
public class ResumenController {
	private final UsuarioRepository usuarioRepository;
	private final EquipoRepository equipoRepository;
	private final SolucionRepository solucionRepository;
	private final AutorizacionService autorizacionService;
	private final ResumenService resumenService;

	public ResumenController(UsuarioRepository usuarioRepository, EquipoRepository equipoRepository,
			SolucionRepository solucionRepository, AutorizacionService autorizacionService,
			ResumenService resumenService) {
		this.usuarioRepository = usuarioRepository;
		this.equipoRepository = equipoRepository;
		this.solucionRepository = solucionRepository;
		this.autorizacionService = autorizacionService;
		this.resumenService = resumenService;
	}

	@GetMapping("/tablero/resumen")
	public String resumen(@AuthenticationPrincipal OAuth2User principal,
			@RequestParam(required = false) Long equipoId,
			@RequestParam(required = false) Long retoId,
			@RequestParam(defaultValue = "7") int dias,
			Model model) {

		Usuario usuario = usuarioRepository.findByEmailIgnoreCase(principal.getAttribute("email"))
				.orElseThrow(() -> new IllegalStateException("Usuario no encontrado en base de datos"));

		Equipo equipo;
		if (usuario.getRol() == RolUsuario.PROFESOR) {
			if (equipoId == null) {
				return "redirect:/profesor/tableros";
			}
			equipo = equipoRepository.findById(equipoId)
					.orElseThrow(() -> new RecursoNoEncontradoException("Equipo no encontrado"));
		} else {
			if (usuario.getEquipo() == null) {
				model.addAttribute("usuario", usuario);
				return "sin-equipo";
			}
			if (equipoId != null && !autorizacionService.puedeVerTablero(usuario.getId(), equipoId)) {
				throw new OperacionNoPermitidaException("No tienes permiso para ver el resumen de otro equipo.");
			}
			equipo = usuario.getEquipo();
		}

		List<Solucion> soluciones = solucionRepository.findByEquipo(equipo);
		if (soluciones.isEmpty()) {
			throw new RecursoNoEncontradoException("El equipo no tiene tableros (retos) activos.");
		}
		Solucion activa = (retoId != null)
				? soluciones.stream().filter(s -> s.getReto().getId().equals(retoId)).findFirst()
						.orElseThrow(() -> new RecursoNoEncontradoException("Reto no encontrado para este equipo."))
				: soluciones.get(0);

		int periodo = Math.min(Math.max(dias, 1), 90);


		model.addAttribute("paginaActiva", "resumen");
		model.addAttribute("resumen", resumenService.obtenerResumen(activa, periodo));
		model.addAttribute("solucionActiva", activa);
		model.addAttribute("soluciones", soluciones);
		model.addAttribute("equipo", equipo);
		model.addAttribute("usuario", usuario);
		return "resumen";
	}

}
