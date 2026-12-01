package com.gambaos.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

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
        http
            .authorizeHttpRequests(auth -> auth
            	.requestMatchers("/", "/login", "/error", "/css/**", "/js/**", "/img/**", "/images/**",
                            "/api/soporte/acceso", "/h2-console/**",
                            "/demo.html", "/presentacion.html").permitAll()
                .requestMatchers("/profesor/**").hasRole("PROFESOR")
                .requestMatchers("/equipos/**", "/perfil/**").hasRole("ALUMNO")
                .requestMatchers(HttpMethod.GET, "/tareas/*/historial").hasAnyRole("ALUMNO", "PROFESOR")
                .requestMatchers(HttpMethod.POST, "/tareas/**").hasRole("ALUMNO")
                .requestMatchers("/tareas/**").hasRole("ALUMNO")
                .requestMatchers("/tablero/**").hasAnyRole("ALUMNO", "PROFESOR")
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                .defaultSuccessUrl("/tablero", true)
                .failureUrl("/login?error")
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}