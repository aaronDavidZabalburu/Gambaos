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
@EnableWebSecurity // Activa la seguridad web en Spring Boot
@EnableMethodSecurity // Permite proteger métodos concretos con anotaciones como @PreAuthorize
public class SecurityConfig {

	// Inyectamos el servicio personalizado que hace el JIT y asigna roles tras el
	// login de Google.
	private final CustomOAuth2UserService customOAuth2UserService;

	public SecurityConfig(CustomOAuth2UserService customOAuth2UserService) {
		this.customOAuth2UserService = customOAuth2UserService;
	}

	/**
	 * Define el filtro de seguridad principal (SecurityFilterChain). Intercepta
	 * todas las peticiones HTTP que llegan al servidor para aplicar las reglas de
	 * acceso.
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		// 1. Configuración de permisos por URL (Quién puede ver qué)
		http.authorizeHttpRequests(
				auth -> auth.
				// Rutas públicas: cualquiera puede entrar sin estar logueado (estilos, imágenes, scripts y base de datos H2)
				requestMatchers("/", "/css/**", "/js/**", "/img/**", "/h2-console/**").permitAll()

						// Rutas exclusivas para profesores (requiere rol ROLE_PROFESOR)
						.requestMatchers("/profesor/**").hasRole("PROFESOR")
						
						// Rutas compartidas para alumnos y profesores (requiere ROLE_ALUMNO o ROLE_PROFESOR)
						.requestMatchers("/tablero/**", "/tareas/**").hasAnyRole("ALUMNO", "PROFESOR")
						
						// Cualquier otra ruta no especificada arriba obliga a iniciar sesión obligatoriamente
						.anyRequest().authenticated())
		
		// 2. Configuración del flujo de inicio de sesión con Google (OAuth2 / OIDC)
				.oauth2Login(
						oauth2 -> oauth2
						// Conectamos Google con nuestro servicio JIT para que registre al usuario y le asigne el rol de la BBDD
						.userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
						
						// Una vez que el usuario hace login con éxito en Google, se le redirige automáticamente aquí
						.defaultSuccessUrl("/tablero", true))
				
				// 3. Excepciones de seguridad para el entorno de desarrollo (Consola H2)
				// Desactiva CSRF (protección contra formularios cruzados) solo para la ruta de H2, si no, daría error 403 al entrar
				.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
				
				// Permite que la consola H2 se dibuje dentro de un marco (iframe) en el navegador
				.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
		
		return http.build();
	}

}
