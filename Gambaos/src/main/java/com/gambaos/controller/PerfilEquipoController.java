package com.gambaos.controller;

import java.security.SecureRandom;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Usuario;
import com.gambaos.repository.EquipoRepository;
import com.gambaos.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/perfil/equipo")
@RequiredArgsConstructor
public class PerfilEquipoController {

    private final UsuarioRepository usuarioRepository;
    private final EquipoRepository equipoRepository;

    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    @PostMapping("/crear")
    @Transactional
    public String crearGrupo(@RequestParam("nombre") String nombre,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        Usuario usuario = getUsuarioActual(authentication);
        String nombreLimpio = nombre != null ? nombre.trim() : "";

        if (nombreLimpio.length() < 2 || nombreLimpio.length() > 100) {
            redirectAttributes.addFlashAttribute("mensajeError", "El nombre del grupo debe tener entre 2 y 100 caracteres.");
            return "redirect:/perfil";
        }

        if (equipoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Ya existe un grupo con ese nombre. Elige otro o únete con su código.");
            return "redirect:/perfil";
        }

        Equipo nuevoEquipo = new Equipo(nombreLimpio, generarCodigoUnico());
        equipoRepository.save(nuevoEquipo);

        usuario.setEquipo(nuevoEquipo);
        usuarioRepository.save(usuario);

        redirectAttributes.addFlashAttribute("mensajeExito", "Grupo «" + nuevoEquipo.getNombre() + "» creado. Ya formas parte de él.");
        return "redirect:/perfil";
    }

    @PostMapping("/unirse")
    @Transactional
    public String unirseAGrupo(@RequestParam("codigo") String codigo,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        Usuario usuario = getUsuarioActual(authentication);
        String codigoLimpio = codigo != null ? codigo.trim().toUpperCase() : "";

        if (codigoLimpio.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensajeError", "Introduce un código de invitación válido.");
            return "redirect:/perfil";
        }

        Equipo equipo = equipoRepository.findByCodigoInvitacionIgnoreCase(codigoLimpio).orElse(null);
        if (equipo == null) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se ha encontrado ningún grupo con el código «" + codigoLimpio + "».");
            return "redirect:/perfil";
        }

        usuario.setEquipo(equipo);
        usuarioRepository.save(usuario);

        redirectAttributes.addFlashAttribute("mensajeExito", "Te has unido al grupo «" + equipo.getNombre() + "».");
        return "redirect:/perfil";
    }

    @PostMapping("/salir")
    @Transactional
    public String salirDelGrupo(Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        Usuario usuario = getUsuarioActual(authentication);

        if (usuario.getEquipo() == null) {
            redirectAttributes.addFlashAttribute("mensajeError", "Actualmente no perteneces a ningún grupo.");
            return "redirect:/perfil";
        }

        String nombreAnterior = usuario.getEquipo().getNombre();
        usuario.setEquipo(null);
        usuarioRepository.save(usuario);

        redirectAttributes.addFlashAttribute("mensajeExito", "Has salido del grupo «" + nombreAnterior + "».");
        return "redirect:/perfil";
    }

    private Usuario getUsuarioActual(Authentication authentication) {
        String email = null;
        if (authentication.getPrincipal() instanceof OAuth2User oauth2User) {
            email = oauth2User.getAttribute("email");
        }
        if (email == null) {
            email = authentication.getName();
        }
        String emailFinal = email;
        return usuarioRepository.findByEmailIgnoreCase(emailFinal)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado: " + emailFinal));
    }

    private String generarCodigoUnico() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder("GAM-");
            for (int i = 0; i < 4; i++) {
                sb.append(CARACTERES.charAt(RANDOM.nextInt(CARACTERES.length())));
            }
            codigo = sb.toString();
        } while (equipoRepository.existsByCodigoInvitacionIgnoreCase(codigo));
        return codigo;
    }
}