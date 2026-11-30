package com.gambaos.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Nivel 2: Test Unitario con Mocks - CustomOAuth2UserService")
public class CustomOAuth2UserServiceTest {

	static final String EMAIL_PROFESOR = "marta.torre@zabalburu.org";
	static final String EMAIL_ALUMNO = "iker.daw@zabalburu.org";
	static final String EMAIL_EXTERNO = "intruso@gmail.com";

	private Usuario usuarioEntity;
	private OAuth2User oAuth2UserSimulado;
	private OAuth2UserRequest userRequestMock;

	@Mock
	private UsuarioRepository usuarioRepository;

	@Mock
	private SecurityConfigProperties securityConfigProperties;

	@Spy
	@InjectMocks
	private CustomOAuth2UserService customOAuth2UserService;

	@BeforeEach
	void setUp() {
		userRequestMock = mock(OAuth2UserRequest.class);
		usuarioEntity = new Usuario(null, "Marta Torre", EMAIL_PROFESOR, null, RolUsuario.ALUMNO);
		usuarioEntity.setId(1L);
	}

	private OAuth2User crearUsuarioGoogle(String email, String nombre, String picture) {
		Map<String, Object> atributos = Map.of("email", email, "name", nombre, "picture", picture);
		return new DefaultOAuth2User(Collections.singletonList(new SimpleGrantedAuthority("OAUTH2_USER")), atributos,
				"email");
	}

	@Test
	@DisplayName("loadUser() debe lanzar excepción y NO guardar cuando el correo no es @zabalburu.org")
	void shouldThrowExceptionWhenEmailDomainIsNotZabalburu() {
		// GIVEN: Un usuario autenticado en Google con correo externo (@gmail.com)
		oAuth2UserSimulado = crearUsuarioGoogle(EMAIL_EXTERNO, "Usuario Externo", "https://img/ext.png");
		doReturn(oAuth2UserSimulado).when(customOAuth2UserService).obtenerUsuarioProveedor(userRequestMock);

		// WHEN & THEN: Debe rechazar el acceso y no interactuar con propiedades ni
		// repositorio
		assertThatThrownBy(() -> customOAuth2UserService.loadUser(userRequestMock))
				.isInstanceOf(OAuth2AuthenticationException.class).hasMessageContaining("@zabalburu.org");

		verifyNoInteractions(securityConfigProperties);
		verifyNoInteractions(usuarioRepository);
	}

	@Test
	@DisplayName("loadUser() debe asignar ROLE_PROFESOR y actualizar datos cuando el correo está autorizado")
	void shouldAssignProfesorRoleWhenEmailIsInProfesoresAutorizados() {
		// GIVEN: Un docente autorizado ya registrado previamente en BD
		oAuth2UserSimulado = crearUsuarioGoogle(EMAIL_PROFESOR, "Marta Torre Actualizada", "https://img/marta.png");
		doReturn(oAuth2UserSimulado).when(customOAuth2UserService).obtenerUsuarioProveedor(userRequestMock);
		when(securityConfigProperties.getProfesoresAutorizados()).thenReturn(List.of(EMAIL_PROFESOR));
		when(usuarioRepository.findByEmailIgnoreCase(EMAIL_PROFESOR)).thenReturn(Optional.of(usuarioEntity));
		when(usuarioRepository.save(usuarioEntity)).thenReturn(usuarioEntity);

		// WHEN: Se ejecuta el flujo de carga OAuth2
		OAuth2User result = customOAuth2UserService.loadUser(userRequestMock);

		// THEN: Debe devolver autoridad ROLE_PROFESOR y actualizar nombre y rol en BD
		assertThat(result).isNotNull();
		assertThat(result.getAuthorities()).extracting("authority").containsExactly("ROLE_PROFESOR");
		assertThat(usuarioEntity.getRol()).isEqualTo(RolUsuario.PROFESOR);
		assertThat(usuarioEntity.getNombre()).isEqualTo("Marta Torre Actualizada");

		verify(usuarioRepository, times(1)).findByEmailIgnoreCase(EMAIL_PROFESOR);
		verify(usuarioRepository, times(1)).save(usuarioEntity);
	}

	@Test
	@DisplayName("loadUser() debe registrar vía JIT un nuevo ALUMNO cuando no existe en BD")
	void shouldRegisterNewAlumnoJITWhenUserDoesNotExist() {
		// GIVEN: Un alumno @zabalburu.org que entra por primera vez
		oAuth2UserSimulado = crearUsuarioGoogle(EMAIL_ALUMNO, "Iker DAW", "https://img/iker.png");
		doReturn(oAuth2UserSimulado).when(customOAuth2UserService).obtenerUsuarioProveedor(userRequestMock);
		when(securityConfigProperties.getProfesoresAutorizados()).thenReturn(List.of(EMAIL_PROFESOR));
		when(usuarioRepository.findByEmailIgnoreCase(EMAIL_ALUMNO)).thenReturn(Optional.empty());
		when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

		// WHEN: Se ejecuta el flujo de carga OAuth2
		OAuth2User result = customOAuth2UserService.loadUser(userRequestMock);

		// THEN: Debe devolver autoridad ROLE_ALUMNO y persistir el alta JIT
		assertThat(result).isNotNull();
		assertThat(result.getAuthorities()).extracting("authority").containsExactly("ROLE_ALUMNO");

		verify(usuarioRepository, times(1)).findByEmailIgnoreCase(EMAIL_ALUMNO);
		verify(usuarioRepository, times(1)).save(any(Usuario.class));
	}

	@Test
	@DisplayName("loadUser() debe lanzar excepción y NO guardar cuando el correo viene nulo")
	void shouldThrowExceptionWhenEmailAttributeIsNull() {
		// GIVEN: Un perfil de proveedor sin atributo email
		oAuth2UserSimulado = new DefaultOAuth2User(Collections.singletonList(new SimpleGrantedAuthority("OAUTH2_USER")),
				Map.of("sub", "12345"), "sub");
		doReturn(oAuth2UserSimulado).when(customOAuth2UserService).obtenerUsuarioProveedor(userRequestMock);

		// WHEN & THEN: Debe lanzar OAuth2AuthenticationException sin tocar BD
		assertThatThrownBy(() -> customOAuth2UserService.loadUser(userRequestMock))
				.isInstanceOf(OAuth2AuthenticationException.class);

		verifyNoInteractions(securityConfigProperties);
		verifyNoInteractions(usuarioRepository);
	}
}