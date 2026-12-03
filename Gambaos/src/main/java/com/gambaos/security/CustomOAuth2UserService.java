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

	protected OAuth2User obtenerUsuarioProveedor(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		return super.loadUser(userRequest);
	}

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		OAuth2User oAuthUser = obtenerUsuarioProveedor(userRequest);

		String email = oAuthUser.getAttribute("email");
		String nombre = oAuthUser.getAttribute("name");
		String avatarUrl = oAuthUser.getAttribute("picture");

		if (email == null || !email.endsWith("@zabalburu.org")) {
			throw new OAuth2AuthenticationException(new OAuth2Error("invalid_domain"),
					"Acceso denegado. Debes utilizar una cuenta del colegio @zabalburu.org para continuar");
		}

		List<String> profesores = securityConfigProperties.getProfesoresAutorizados();

		RolUsuario rolAsignado = (profesores != null && profesores.contains(email)) ? RolUsuario.PROFESOR
				: RolUsuario.ALUMNO;

		Optional<Usuario> usuarioOpt = usuarioRepository.findByEmailIgnoreCase(email);
		Usuario usuario;

		if (usuarioOpt.isPresent()) {
			usuario = usuarioOpt.get();
			usuario.setNombre(nombre);
			usuario.setAvatarUrl(avatarUrl);
			usuario.setRol(rolAsignado);
			usuarioRepository.save(usuario);
		} else {
			usuario = new Usuario();
			usuario.setEmail(email);
			usuario.setNombre(nombre);
			usuario.setAvatarUrl(avatarUrl);
			usuario.setRol(rolAsignado);
			
			if (avatarUrl != null && avatarUrl.length() > 4096) {
				avatarUrl = null;
			}
			
			usuarioRepository.save(usuario);
		}

		GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name());
		List<GrantedAuthority> authorities = Collections.singletonList(authority);

		return new DefaultOAuth2User(authorities, oAuthUser.getAttributes(), "email");
	}
}