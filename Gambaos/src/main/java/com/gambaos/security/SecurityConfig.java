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

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Eximir el endpoint público de soporte de acceso del token CSRF
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/soporte/**")
            )

            // 2. Permisos de rutas (públicas + control por rol ALUMNO / PROFESOR)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/login",
                    "/login/**",
                    "/oauth2/**",
                    "/error",
                    "/css/**",
                    "/js/**",
                    "/img/**",
                    "/images/**",
                    "/favicon.ico",
                    "/api/soporte/**",
                    "/h2-console/**"
                ).permitAll()
                .requestMatchers("/profesor/**").hasRole("PROFESOR")
                .requestMatchers("/equipos/**", "/perfil/**").hasRole("ALUMNO")
                .requestMatchers(HttpMethod.GET, "/tareas/*/historial").hasAnyRole("ALUMNO", "PROFESOR")
                .requestMatchers(HttpMethod.POST, "/tareas/**").hasRole("ALUMNO")
                .requestMatchers("/tareas/**").hasRole("ALUMNO")
                .requestMatchers("/tablero/**").hasAnyRole("ALUMNO", "PROFESOR")
                .anyRequest().authenticated()
            )

            // 3. Login con Google OAuth2
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .defaultSuccessUrl("/tablero", true)
            )

            // 4. Cierre de sesión
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}