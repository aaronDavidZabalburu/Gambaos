package com.gambaos.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.dto.request.TareaMovimientoDTO;
import com.gambaos.dto.response.TareaKanbanDTO;
import com.gambaos.repository.UsuarioRepository;
import com.gambaos.service.TareaSeguimientoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/tareas")
public class TareaController {
	private final TareaSeguimientoService tareaService;
	private final UsuarioRepository usuarioRepository;

	public TareaController(TareaSeguimientoService tareaService, UsuarioRepository usuarioRepository) {
		this.tareaService = tareaService;
		this.usuarioRepository = usuarioRepository;
	}

	@GetMapping("/tareas/id/{id}")
	public ModelAndView getDetalleTarea(@PathVariable Long id, @AuthenticationPrincipal OAuth2User principal) {
		ModelAndView mv = new ModelAndView("tareas/detalle");
		Usuario usuarioLogueado = obtenerUsuarioAutenticado(principal);

		Tarea tarea = tareaService.buscarPorIdYEquipo(id, usuarioLogueado.getEquipo()).orElse(null);

		if (tarea != null) {
			mv.addObject("tareaDetallada", tarea);
			mv.addObject("historial", tarea.getSeguimientos());
		} else {
			mv.setViewName("redirect:/tablero");
		}
		return mv;
	}

	@GetMapping("/tareas/crear")
	public String crearFormularioTarea(@AuthenticationPrincipal OAuth2User principal, Model model) {
		Usuario usuarioLogueado = obtenerUsuarioAutenticado(principal);

		if (usuarioLogueado.getEquipo() == null) {
			return "redirect:/tablero";
		}

		TareaCreacionDTO dto = new TareaCreacionDTO("", "", null, usuarioLogueado.getId());

		model.addAttribute("tareaCreacionDTO", dto);
		model.addAttribute("miembrosEquipo", usuarioRepository.findByEquipo(usuarioLogueado.getEquipo()));

		return "tareas/crear";
	}

	@PostMapping
	public String crearTarea(@AuthenticationPrincipal OAuth2User principal, @ModelAttribute TareaCreacionDTO dto,
			RedirectAttributes atts) {

		Usuario usuarioLogueado = obtenerUsuarioAutenticado(principal);

		tareaService.crearNuevaTarea(dto, usuarioLogueado);

		atts.addFlashAttribute("mensaje", "¡Tarea creada con éxito en el Backlog!");
		return "redirect:/tablero";
	}

	// Equivalente a eliminar
	@PostMapping("/tareas/eliminar/{id}")
	public String eliminarTarea(@PathVariable Long id, RedirectAttributes atts) {
		tareaService.eliminarPorId(id);
		atts.addFlashAttribute("mensaje", "Tarea eliminada correctamente.");
		return "redirect:/tablero";
	}

	@PostMapping("/mover")
	@ResponseBody
	public ResponseEntity<TareaKanbanDTO> moverTarea(@Valid @RequestBody TareaMovimientoDTO dto) {
		TareaKanbanDTO tareaActualizada = tareaService.moverTarea(dto);
		return ResponseEntity.ok(tareaActualizada);
	}
	
	private Usuario obtenerUsuarioAutenticado(OAuth2User principal) {
        String email = principal.getAttribute("email");
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
    }
}
