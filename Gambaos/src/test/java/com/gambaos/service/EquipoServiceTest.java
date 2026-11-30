package com.gambaos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Reto;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.exception.OperacionNoPermitidaException;
import com.gambaos.exception.RecursoNoEncontradoException;
import com.gambaos.exception.ReglaNegocioException;
import com.gambaos.repository.EquipoRepository;
import com.gambaos.repository.RetoRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("EquipoService")
class EquipoServiceTest {

    @Mock
    private EquipoRepository equipoRepository;

    @Mock
    private RetoRepository retoRepository;

    @Mock
    private SolucionRepository solucionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private EquipoService equipoService;

    private Usuario alumnoSinEquipo;
    private Usuario alumnoConEquipo;
    private Usuario profesor;
    private Equipo equipoExistente;
    private Reto retoActivo;

    @BeforeEach
    void setUp() {
        equipoExistente = new Equipo("DAW2-Gambaos", "GMB-2026");
        equipoExistente.setId(1L);

        retoActivo = new Reto("Reto 03: Mapeando el Caos", "Descripción");
        retoActivo.setId(1L);

        alumnoSinEquipo = new Usuario(null, "Nuevo Alumno", "nuevo@zabalburu.org", null, RolUsuario.ALUMNO);
        alumnoSinEquipo.setId(10L);

        alumnoConEquipo = new Usuario(equipoExistente, "Alumno Asignado", "asignado@zabalburu.org", null, RolUsuario.ALUMNO);
        alumnoConEquipo.setId(11L);

        profesor = new Usuario(null, "Profe", "marta.torre@zabalburu.org", null, RolUsuario.PROFESOR);
        profesor.setId(99L);
    }

    @Test
    @DisplayName("crearEquipoConTablero() crea equipo con código GMB-XXXX, genera Solucion y vincula al alumno")
    void crearEquipoConTablero_Exito() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.existsByNombreIgnoreCase("DAW2-Alfa")).thenReturn(false);
        when(retoRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(retoActivo));
        when(equipoRepository.existsByCodigoInvitacionIgnoreCase(anyString())).thenReturn(false);
        when(equipoRepository.saveAndFlush(any(Equipo.class))).thenAnswer(inv -> {
            Equipo e = inv.getArgument(0);
            e.setId(2L);
            return e;
        });

        Equipo creado = equipoService.crearEquipoConTablero(
                "  DAW2-Alfa  ", "https://github.com/zabalburu/alfa", alumnoSinEquipo);

        assertThat(creado.getId()).isEqualTo(2L);
        assertThat(creado.getNombre()).isEqualTo("DAW2-Alfa");
        assertThat(creado.getCodigoInvitacion()).matches("^GMB-\\d{4}$");
        assertThat(alumnoSinEquipo.getEquipo()).isEqualTo(creado);
        verify(solucionRepository).save(any(Solucion.class));
        verify(usuarioRepository).save(alumnoSinEquipo);
    }

    @Test
    @DisplayName("crearEquipoConTablero() rechaza si el alumno ya tiene equipo")
    void crearEquipoConTablero_AlumnoYaTieneEquipo_LanzaReglaNegocio() {
        when(usuarioRepository.findById(11L)).thenReturn(Optional.of(alumnoConEquipo));

        assertThatThrownBy(() -> equipoService.crearEquipoConTablero(
                "Otro Equipo", "https://github.com/zabalburu/otro", alumnoConEquipo))
                .isInstanceOf(ReglaNegocioException.class);

        verifyNoInteractions(equipoRepository, solucionRepository);
    }

    @Test
    @DisplayName("crearEquipoConTablero() rechaza si el nombre del equipo ya existe")
    void crearEquipoConTablero_NombreDuplicado_LanzaReglaNegocio() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.existsByNombreIgnoreCase("DAW2-Gambaos")).thenReturn(true);

        assertThatThrownBy(() -> equipoService.crearEquipoConTablero(
                "DAW2-Gambaos", "https://github.com/zabalburu/gambaos", alumnoSinEquipo))
                .isInstanceOf(ReglaNegocioException.class);

        verifyNoInteractions(solucionRepository);
    }

    @Test
    @DisplayName("crearEquipoConTablero() rechaza si la URL no es un repositorio válido de GitHub")
    void crearEquipoConTablero_UrlInvalida_LanzaReglaNegocio() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.existsByNombreIgnoreCase("DAW2-Beta")).thenReturn(false);

        assertThatThrownBy(() -> equipoService.crearEquipoConTablero(
                "DAW2-Beta", "https://gitlab.com/no-valido", alumnoSinEquipo))
                .isInstanceOf(ReglaNegocioException.class);

        verifyNoInteractions(solucionRepository);
    }

    @Test
    @DisplayName("crearEquipoConTablero() rechaza a un PROFESOR")
    void crearEquipoConTablero_Profesor_LanzaOperacionNoPermitida() {
        assertThatThrownBy(() -> equipoService.crearEquipoConTablero(
                "Equipo Profe", "https://github.com/zabalburu/profe", profesor))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verifyNoInteractions(equipoRepository, solucionRepository, usuarioRepository);
    }

    @Test
    @DisplayName("unirseAEquipoPorCodigo() normaliza el código y vincula al alumno")
    void unirseAEquipoPorCodigo_Exito() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.findByCodigoInvitacionIgnoreCase("GMB-2026")).thenReturn(Optional.of(equipoExistente));

        Equipo unido = equipoService.unirseAEquipoPorCodigo("  gmb-2026  ", alumnoSinEquipo);

        assertThat(unido).isEqualTo(equipoExistente);
        assertThat(alumnoSinEquipo.getEquipo()).isEqualTo(equipoExistente);
        verify(usuarioRepository).save(alumnoSinEquipo);
    }

    @Test
    @DisplayName("unirseAEquipoPorCodigo() lanza RecursoNoEncontrado si el código no existe")
    void unirseAEquipoPorCodigo_CodigoInexistente_LanzaNotFound() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.findByCodigoInvitacionIgnoreCase("GMB-9999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipoService.unirseAEquipoPorCodigo("GMB-9999", alumnoSinEquipo))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("unirseAEquipoPorCodigo() rechaza si el alumno ya tiene equipo")
    void unirseAEquipoPorCodigo_AlumnoYaTieneEquipo_LanzaReglaNegocio() {
        when(usuarioRepository.findById(11L)).thenReturn(Optional.of(alumnoConEquipo));

        assertThatThrownBy(() -> equipoService.unirseAEquipoPorCodigo("GMB-2026", alumnoConEquipo))
                .isInstanceOf(ReglaNegocioException.class);

        verifyNoInteractions(equipoRepository);
    }
}