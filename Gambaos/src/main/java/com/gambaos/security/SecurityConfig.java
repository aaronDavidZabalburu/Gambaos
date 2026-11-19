package com.gambaos.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Clase principal de configuración de seguridad (Spring Security 6).
 * Controlando quién puede entrar, a qué páginas puede acceder y cómo se realiza
 * el inicio de sesión.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;

    public SecurityConfig(CustomOAuth2UserService customOAuth2UserService) {
        this.customOAuth2UserService = customOAuth2UserService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(
                auth -> auth
                        // 1. Añadimos "/login" a las rutas públicas para que se pueda ver la página
                        .requestMatchers("/", "/login", "/css/**", "/js/**", "/img/**", "/h2-console/**").permitAll()
                        .requestMatchers("/profesor/**").hasRole("PROFESOR")
                        .requestMatchers("/tablero/**", "/tareas/**").hasAnyRole("ALUMNO", "PROFESOR")
                        .anyRequest().authenticated()
        )
        
        // 2. Vinculamos el formulario tradicional de tu nueva plantilla HTML
        .formLogin(form -> form
                .loginPage("/login") // Indica la ruta de tu controlador de login
                .defaultSuccessUrl("/tablero", true)
                .permitAll()
        )

        // 3. Mantenemos tu configuración de Google, pero le indicamos que la página de login es la nuestra
        .oauth2Login(oauth2 -> oauth2
                .loginPage("/login") // Evita la redirección automática a Google; primero muestra tu web
                .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                .defaultSuccessUrl("/tablero", true)
        )
        
        .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
        .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        
        return http.build();
    }
}