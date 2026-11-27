package com.gambaos.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import com.gambaos.domain.Usuario;
import com.gambaos.repository.UsuarioRepository;

@Service
public class CustomOAuth2UserService extends OidcUserService {

    private final UsuarioRepository usuarioRepository;

    public CustomOAuth2UserService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        String email = oidcUser.getEmail();
        System.out.println(">>> GOOGLE LOGIN INTENTANDO CON EMAIL: " + email);
        String avatarUrl = oidcUser.getPicture();

        if (email == null || (!email.endsWith("@zabalburu.org") && !email.endsWith("@zabalburu.eus"))) {
            System.out.println(">>> ERROR: DOMINIO NO PERMITIDO: " + email);
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_domain"),
                    "Solo se permiten cuentas institucionales de Zabalburu.");
        }

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> {
                    System.out.println(">>> ERROR: EL EMAIL NO EXISTE EN H2: " + email);
                    return new OAuth2AuthenticationException(new OAuth2Error("user_not_found"),
                            "El usuario no está dado de alta en Gambaos.");
                });

        if (avatarUrl != null && (usuario.getAvatarUrl() == null || !usuario.getAvatarUrl().equals(avatarUrl))) {
            usuario.setAvatarUrl(avatarUrl);
            usuarioRepository.save(usuario);
        }

        Set<GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));

        return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo(), "email");
    }
}