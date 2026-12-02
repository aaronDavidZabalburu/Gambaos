package com.gambaos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Reto;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.exception.OperacionNoPermitidaException;
import com.gambaos.exception.RecursoNoEncontradoException;
import com.gambaos.exception.ReglaNegocioException;
import com.gambaos.repository.EquipoRepository;
import com.gambaos.repository.RetoRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.TareaRepository;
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

    @Mock
    private TareaRepository tareaRepository;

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
    @DisplayName("crearEquipoConTablero() crea equipo con código GMB-XXXX reutilizando reto existente por título")
    void crearEquipoConTablero_RetoExistente_Exito() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.existsByNombreIgnoreCase("DAW2-Alfa")).thenReturn(false);
        when(retoRepository.findByTituloIgnoreCase("Reto 03: Mapeando el Caos")).thenReturn(Optional.of(retoActivo));
        when(equipoRepository.existsByCodigoInvitacionIgnoreCase(anyString())).thenReturn(false);
        when(equipoRepository.saveAndFlush(any(Equipo.class))).thenAnswer(inv -> {
            Equipo e = inv.getArgument(0);
            e.setId(2L);
            return e;
        });

        Equipo creado = equipoService.crearEquipoConTablero(
                "  DAW2-Alfa  ", "https://github.com/zabalburu/alfa", "  Reto 03: Mapeando el Caos  ", alumnoSinEquipo);

        assertThat(creado.getId()).isEqualTo(2L);
        assertThat(creado.getNombre()).isEqualTo("DAW2-Alfa");
        assertThat(creado.getCodigoInvitacion()).matches("^GMB-\\d{4}$");
        assertThat(alumnoSinEquipo.getEquipo()).isEqualTo(creado);
        verify(solucionRepository).save(any(Solucion.class));
        verify(usuarioRepository).save(alumnoSinEquipo);
    }

    @Test
    @DisplayName("crearEquipoConTablero() permite crear equipo sin URL de GitHub (ASIR)")
    void crearEquipoConTablero_SinRepositorioUrl_Exito() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.existsByNombreIgnoreCase("ASIR-Grupo1")).thenReturn(false);
        when(retoRepository.findByTituloIgnoreCase("Reto 03: Mapeando el Caos")).thenReturn(Optional.of(retoActivo));
        when(equipoRepository.existsByCodigoInvitacionIgnoreCase(anyString())).thenReturn(false);
        when(equipoRepository.saveAndFlush(any(Equipo.class))).thenAnswer(inv -> {
            Equipo e = inv.getArgument(0);
            e.setId(4L);
            return e;
        });

        Equipo creado = equipoService.crearEquipoConTablero(
                "ASIR-Grupo1", "   ", "Reto 03: Mapeando el Caos", alumnoSinEquipo);

        ArgumentCaptor<Solucion> solucionCaptor = ArgumentCaptor.forClass(Solucion.class);
        verify(solucionRepository).save(solucionCaptor.capture());

        assertThat(creado.getNombre()).isEqualTo("ASIR-Grupo1");
        assertThat(solucionCaptor.getValue().getRepositorioUrl()).isNull();
    }

    @Test
    @DisplayName("crearEquipoConTablero() crea un nuevo Reto si el título escrito no existe en BD")
    void crearEquipoConTablero_NuevoReto_CreaRetoYTablero() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.existsByNombreIgnoreCase("ASIR-Redes")).thenReturn(false);
        when(retoRepository.findByTituloIgnoreCase("Reto 02: Infraestructura Segura")).thenReturn(Optional.empty());
        when(retoRepository.save(any(Reto.class))).thenAnswer(inv -> {
            Reto r = inv.getArgument(0);
            r.setId(5L);
            return r;
        });
        when(equipoRepository.existsByCodigoInvitacionIgnoreCase(anyString())).thenReturn(false);
        when(equipoRepository.saveAndFlush(any(Equipo.class))).thenAnswer(inv -> {
            Equipo e = inv.getArgument(0);
            e.setId(3L);
            return e;
        });

        Equipo creado = equipoService.crearEquipoConTablero(
                "ASIR-Redes", null, "Reto 02: Infraestructura Segura", alumnoSinEquipo);

        assertThat(creado.getNombre()).isEqualTo("ASIR-Redes");
        verify(retoRepository).save(any(Reto.class));
        verify(solucionRepository).save(any(Solucion.class));
    }

    @Test
    @DisplayName("crearEquipoConTablero() rechaza si el nombre del reto está vacío")
    void crearEquipoConTablero_RetoVacio_LanzaReglaNegocio() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.existsByNombreIgnoreCase("DAW2-Beta")).thenReturn(false);

        assertThatThrownBy(() -> equipoService.crearEquipoConTablero(
                "DAW2-Beta", "https://github.com/zabalburu/beta", "   ", alumnoSinEquipo))
                .isInstanceOf(ReglaNegocioException.class);

        verifyNoInteractions(solucionRepository);
    }

    @Test
    @DisplayName("crearEquipoConTablero() rechaza si el alumno ya tiene equipo")
    void crearEquipoConTablero_AlumnoYaTieneEquipo_LanzaReglaNegocio() {
        when(usuarioRepository.findById(11L)).thenReturn(Optional.of(alumnoConEquipo));

        assertThatThrownBy(() -> equipoService.crearEquipoConTablero(
                "Otro Equipo", "https://github.com/zabalburu/otro", "Reto 03", alumnoConEquipo))
                .isInstanceOf(ReglaNegocioException.class);

        verifyNoInteractions(equipoRepository, solucionRepository);
    }

    @Test
    @DisplayName("crearEquipoConTablero() rechaza si la URL informada no es de GitHub")
    void crearEquipoConTablero_UrlInvalida_LanzaReglaNegocio() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.existsByNombreIgnoreCase("DAW2-Beta")).thenReturn(false);

        assertThatThrownBy(() -> equipoService.crearEquipoConTablero(
                "DAW2-Beta", "https://gitlab.com/no-valido", "Reto 03", alumnoSinEquipo))
                .isInstanceOf(ReglaNegocioException.class);

        verifyNoInteractions(solucionRepository);
    }

    @Test
    @DisplayName("crearEquipoConTablero() rechaza a un PROFESOR")
    void crearEquipoConTablero_Profesor_LanzaOperacionNoPermitida() {
        assertThatThrownBy(() -> equipoService.crearEquipoConTablero(
                "Equipo Profe", "https://github.com/zabalburu/profe", "Reto 03", profesor))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verifyNoInteractions(equipoRepository, solucionRepository, usuarioRepository);
    }

    @Test
    @DisplayName("unirseAEquipoPorCodigo() normaliza el código, vincula al alumno y crea Solucion si no existía")
    void unirseAEquipoPorCodigo_Exito() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(alumnoSinEquipo));
        when(equipoRepository.findByCodigoInvitacionIgnoreCase("GMB-2026")).thenReturn(Optional.of(equipoExistente));
        when(solucionRepository.findByEquipo(equipoExistente)).thenReturn(List.of());
        when(retoRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(retoActivo));

        Equipo unido = equipoService.unirseAEquipoPorCodigo("  gmb-2026  ", alumnoSinEquipo);

        assertThat(unido).isEqualTo(equipoExistente);
        assertThat(alumnoSinEquipo.getEquipo()).isEqualTo(equipoExistente);
        verify(solucionRepository).save(any(Solucion.class));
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
    @DisplayName("salirOEliminarEquipo() desvincula al alumno y elimina tareas, soluciones y equipo si queda vacío")
    void salirOEliminarEquipo_UltimoMiembro_EliminaEnCascada() {
        Solucion sol = new Solucion(equipoExistente, retoActivo, "https://github.com/zabalburu/gambaos");
        Tarea tarea = new Tarea(sol, alumnoConEquipo, alumnoConEquipo, "T1", "Desc", PrioridadTarea.MEDIA);

        when(usuarioRepository.findById(11L)).thenReturn(Optional.of(alumnoConEquipo));
        when(usuarioRepository.findByEquipo(equipoExistente)).thenReturn(List.of());
        when(solucionRepository.findByEquipo(equipoExistente)).thenReturn(List.of(sol));
        when(tareaRepository.findBySolucion(sol)).thenReturn(List.of(tarea));

        equipoService.salirOEliminarEquipo(alumnoConEquipo);

        assertThat(alumnoConEquipo.getEquipo()).isNull();
        verify(tareaRepository).deleteAll(List.of(tarea));
        verify(solucionRepository).deleteAll(List.of(sol));
        verify(equipoRepository).delete(equipoExistente);
    }
}