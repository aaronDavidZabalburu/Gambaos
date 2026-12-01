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
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/soporte/**", "/h2-console/**")
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )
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
                .defaultSuccessUrl("/tablero", true)
                .failureUrl("/login?error")
            )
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