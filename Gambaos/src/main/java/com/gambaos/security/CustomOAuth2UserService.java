package com.gambaos.security;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.repository.UsuarioRepository;

/**
 * Servicio personalizado para gestionar la autenticación OAuth2 con Google.
 * Intercepta el proceso de inicio de sesión para validar el dominio
 * institucional, realizar el aprovisionamiento Just-In-Time (JIT) en la base de
 * datos y asignar roles.
 */
@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

	private final UsuarioRepository usuarioRepository;
	private final SecurityConfigProperties securityConfigProperties;

	@Autowired
	public CustomOAuth2UserService(UsuarioRepository usuarioRepository,
			SecurityConfigProperties securityConfigProperties) {
		this.usuarioRepository = usuarioRepository;
		this.securityConfigProperties = securityConfigProperties;
	}

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		// TODO Auto-generated method stub

		// 1. Delegamos en el servicio por defecto de Spring Security para conectar con Google y obtener el perfil
		OAuth2User oAuthUser = super.loadUser(userRequest);

		// 2. Extraemos los atributos clave devueltos por el proveedor (Google)
		String email = oAuthUser.getAttribute("email");
		String nombre = oAuthUser.getAttribute("name");
		String avatarUrl = oAuthUser.getAttribute("picture");

		// 3. Si el email es null o no termina en @zabalburu.org lanzamos una exception
		if (email == null || !email.endsWith("@zabalburu.org")) {
			throw new OAuth2AuthenticationException(new OAuth2Error("invalid_domain"),
					"Acceso denegado. Debes utilizar una cuenta del colegio @zabalburu.org para continuar");
		}

		// 4. Verificamos si el correo del usuario figura en la lista de profesores cargada desde el YAML
		List<String> profesores = securityConfigProperties.getProfesoresAutorizados();

		RolUsuario rolAsignado = (profesores != null && profesores.contains(email)) ? RolUsuario.PROFESOR
				: RolUsuario.ALUMNO;

		// 5. Buscamos si el usuario ya existe en MySQL/H2 (ignorando mayúsculas)
		Optional<Usuario> usuarioOpt = usuarioRepository.findByEmailIgnoreCase(email);
		Usuario usuario;

		if (usuarioOpt.isPresent()) {
			// Si ya está registrado, actualizamos sus datos por si hubieran cambiado en Google
			usuario = usuarioOpt.get();
			usuario.setNombre(nombre);
			usuario.setAvatarUrl(avatarUrl);
			usuario.setRol(rolAsignado);
			usuarioRepository.save(usuario);
		} else {
			// Si NO esta registrado, lo registramos automáticamente en la base de datos con su rol correspondiente
			usuario = new Usuario();
			usuario.setEmail(email);
			usuario.setNombre(nombre);
			usuario.setAvatarUrl(avatarUrl);
			usuario.setRol(rolAsignado); 
			usuarioRepository.save(usuario);
		}

		// 6. Mapeamos el rol de nuestra BBDD al sistema de autoridades que entiende Spring Security ("ROLE_...")
		GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name());

		List<GrantedAuthority> authorities = Collections.singletonList(authority);

		// 7. Retornamos el objeto unificado combinando los permisos de Spring con los atributos de Google
		return new DefaultOAuth2User(authorities, oAuthUser.getAttributes(), "email");
	}

}
