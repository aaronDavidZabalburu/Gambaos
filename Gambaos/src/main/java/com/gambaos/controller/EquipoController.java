package com.gambaos.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Usuario;
import com.gambaos.exception.GambaosException;
import com.gambaos.repository.UsuarioRepository;
import com.gambaos.service.EquipoService;

@Controller
@RequestMapping("/equipos")
public class EquipoController {

    private final EquipoService equipoService;
    private final UsuarioRepository usuarioRepository;

    public EquipoController(EquipoService equipoService, UsuarioRepository usuarioRepository) {
        this.equipoService = equipoService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/crear")
    public String crearEquipo(
            @AuthenticationPrincipal OAuth2User principal,
            @RequestParam String nombre,
            @RequestParam String tituloReto,
            @RequestParam(required = false) String repositorioUrl,
            @RequestParam(defaultValue = "tablero") String origen,
            RedirectAttributes atts) {
        try {
            Usuario usuario = obtenerUsuarioAutenticado(principal);
            Equipo equipo = equipoService.crearEquipoConTablero(nombre, repositorioUrl, tituloReto, usuario);
            atts.addFlashAttribute("mensaje",
                    "Equipo '" + equipo.getNombre() + "' creado. Código de invitación: " + equipo.getCodigoInvitacion());
            return "redirect:/tablero";
        } catch (GambaosException e) {
            atts.addFlashAttribute("error", e.getMessage());
            atts.addFlashAttribute("nombrePrevio", nombre);
            atts.addFlashAttribute("retoPrevio", tituloReto);
            atts.addFlashAttribute("repoPrevio", repositorioUrl);
        } catch (Exception e) {
            atts.addFlashAttribute("error", "Error interno al crear el equipo.");
        }
        return "perfil".equalsIgnoreCase(origen) ? "redirect:/perfil" : "redirect:/tablero";
    }

    @PostMapping("/unirse")
    public String unirseAEquipo(
            @AuthenticationPrincipal OAuth2User principal,
            @RequestParam String codigoInvitacion,
            @RequestParam(defaultValue = "tablero") String origen,
            RedirectAttributes atts) {
        try {
            Usuario usuario = obtenerUsuarioAutenticado(principal);
            Equipo equipo = equipoService.unirseAEquipoPorCodigo(codigoInvitacion, usuario);
            atts.addFlashAttribute("mensaje", "Te has unido correctamente al equipo '" + equipo.getNombre() + "'.");
            return "redirect:/tablero";
        } catch (GambaosException e) {
            atts.addFlashAttribute("error", e.getMessage());
            atts.addFlashAttribute("codigoPrevio", codigoInvitacion);
        } catch (Exception e) {
            atts.addFlashAttribute("error", "Error interno al unirte al equipo.");
        }
        return "perfil".equalsIgnoreCase(origen) ? "redirect:/perfil" : "redirect:/tablero";
    }

    @PostMapping("/salir")
    public String salirDeEquipo(
            @AuthenticationPrincipal OAuth2User principal,
            RedirectAttributes atts) {
        try {
            Usuario usuario = obtenerUsuarioAutenticado(principal);
            equipoService.salirOEliminarEquipo(usuario);
            atts.addFlashAttribute("mensaje", "Has salido del equipo correctamente.");
        } catch (GambaosException e) {
            atts.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            atts.addFlashAttribute("error", "Error interno al salir del equipo.");
        }
        return "redirect:/perfil";
    }

    private Usuario obtenerUsuarioAutenticado(OAuth2User principal) {
        String email = principal.getAttribute("email");
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado en base de datos."));
    }
}