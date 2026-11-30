package com.gambaos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
import com.gambaos.domain.Fase;
import com.gambaos.domain.Reto;
import com.gambaos.domain.Seguimiento;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.domain.keys.SolucionId;
import com.gambaos.dto.request.TareaCreacionDTO;
import com.gambaos.dto.request.TareaMovimientoDTO;
import com.gambaos.dto.response.TareaKanbanDTO;
import com.gambaos.exception.OperacionNoPermitidaException;
import com.gambaos.exception.ReglaNegocioException;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.SeguimientoRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.TareaRepository;
import com.gambaos.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("TableroService")
class TableroServiceTest {

    @Mock
    private SolucionRepository solucionRepository;

    @Mock
    private SeguimientoRepository seguimientoRepository;

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private FaseRepository faseRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private TableroService tableroService;

    private Solucion solucion;
    private Usuario alumnoCreador;
    private Usuario alumnoResponsable;
    private Usuario otroAlumno;
    private Usuario profesor;
    private Fase fasePendiente;
    private Fase faseProceso;
    private Fase faseBloqueado;
    private Fase faseFinalizado;
    private Tarea tareaExistente;

    @BeforeEach
    void setUp() {
        Equipo equipo = new Equipo("DAW2-Gambaos");
        equipo.setId(1L);

        Reto reto = new Reto("Reto 03", "Descripción");
        reto.setId(1L);

        solucion = new Solucion(equipo, reto, "https://github.com/zabalburu/gambaos");

        alumnoCreador = crearUsuario(10L, equipo, "Creador", "creador@zabalburu.org", RolUsuario.ALUMNO);
        alumnoResponsable = crearUsuario(11L, equipo, "Responsable", "resp@zabalburu.org", RolUsuario.ALUMNO);
        otroAlumno = crearUsuario(12L, equipo, "Otro", "otro@zabalburu.org", RolUsuario.ALUMNO);
        profesor = crearUsuario(99L, null, "Profe", "marta.torre@zabalburu.org", RolUsuario.PROFESOR);

        fasePendiente = crearFase(1L, "PENDIENTE", 1);
        faseProceso = crearFase(2L, "EN PROCESO", 2);
        faseBloqueado = crearFase(3L, "BLOQUEADO", 3);
        faseFinalizado = crearFase(4L, "FINALIZADO", 4);

        tareaExistente = new Tarea(solucion, alumnoCreador, alumnoResponsable,
                "Configurar Tests", "Detalle", PrioridadTarea.ALTA);
        tareaExistente.setId(50L);
        tareaExistente.getSeguimientos().add(new Seguimiento(tareaExistente, fasePendiente, null));
    }

    private Usuario crearUsuario(Long id, Equipo equipo, String nombre, String email, RolUsuario rol) {
        Usuario u = new Usuario(equipo, nombre, email, null, rol);
        u.setId(id);
        return u;
    }

    private Fase crearFase(Long id, String nombre, int orden) {
        Fase f = new Fase(nombre, orden);
        f.setId(id);
        return f;
    }

    @Test
    @DisplayName("crearTarea() guarda la tarea y registra el seguimiento inicial en PENDIENTE")
    void crearTarea_DeberiaGuardarTareaYCrearSeguimientoInicial() {
        TareaCreacionDTO dto = new TareaCreacionDTO(1L, 1L, "Nueva tarea", "Desc", PrioridadTarea.MEDIA, 11L);

        when(usuarioRepository.findByEmailIgnoreCase("creador@zabalburu.org")).thenReturn(Optional.of(alumnoCreador));
        when(usuarioRepository.findById(11L)).thenReturn(Optional.of(alumnoResponsable));
        when(solucionRepository.findById(new SolucionId(1L, 1L))).thenReturn(Optional.of(solucion));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(inv -> {
            Tarea t = inv.getArgument(0);
            t.setId(100L);
            return t;
        });
        when(faseRepository.findByNombreIgnoreCase("PENDIENTE")).thenReturn(Optional.of(fasePendiente));

        TareaKanbanDTO resultado = tableroService.crearTarea(dto, "creador@zabalburu.org");

        assertThat(resultado.id()).isEqualTo(100L);
        assertThat(resultado.fase()).isEqualTo("PENDIENTE");
        assertThat(resultado.responsable().id()).isEqualTo(11L);
        verify(seguimientoRepository).save(any(Seguimiento.class));
    }

    @Test
    @DisplayName("crearTarea() rechaza a un PROFESOR (modo solo lectura)")
    void crearTarea_Profesor_LanzaOperacionNoPermitida() {
        TareaCreacionDTO dto = new TareaCreacionDTO(1L, 1L, "Tarea Profe", "Desc", PrioridadTarea.ALTA, 11L);
        when(usuarioRepository.findByEmailIgnoreCase("marta.torre@zabalburu.org")).thenReturn(Optional.of(profesor));

        assertThatThrownBy(() -> tableroService.crearTarea(dto, "marta.torre@zabalburu.org"))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verifyNoInteractions(tareaRepository, seguimientoRepository, solucionRepository);
    }

    @Test
    @DisplayName("editarTarea() rechaza a un PROFESOR (modo solo lectura)")
    void editarTarea_Profesor_LanzaOperacionNoPermitida() {
        assertThatThrownBy(() -> tableroService.editarTarea(
                50L, "Editado", "Desc", PrioridadTarea.MEDIA, 11L, 2L, null, profesor))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verifyNoInteractions(tareaRepository, seguimientoRepository);
    }

    @Test
    @DisplayName("moverTarea() rechaza si el alumno no es el responsable de la tarea")
    void moverTarea_AlumnoNoResponsable_LanzaOperacionNoPermitida() {
        TareaMovimientoDTO dto = new TareaMovimientoDTO(50L, 2L, null);
        when(tareaRepository.findById(50L)).thenReturn(Optional.of(tareaExistente));

        assertThatThrownBy(() -> tableroService.moverTarea(dto, otroAlumno))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verify(seguimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("moverTarea() rechaza a un PROFESOR (modo solo lectura)")
    void moverTarea_Profesor_LanzaOperacionNoPermitida() {
        TareaMovimientoDTO dto = new TareaMovimientoDTO(50L, 2L, null);

        assertThatThrownBy(() -> tableroService.moverTarea(dto, profesor))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verifyNoInteractions(tareaRepository, seguimientoRepository, faseRepository);
    }

    @Test
    @DisplayName("moverTarea() falla si la tarea ya está en la fase destino")
    void moverTarea_MismaFase_LanzaReglaNegocio() {
        TareaMovimientoDTO dto = new TareaMovimientoDTO(50L, 1L, null);
        when(tareaRepository.findById(50L)).thenReturn(Optional.of(tareaExistente));
        when(faseRepository.findById(1L)).thenReturn(Optional.of(fasePendiente));

        assertThatThrownBy(() -> tableroService.moverTarea(dto, alumnoResponsable))
                .isInstanceOf(ReglaNegocioException.class);

        verify(seguimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("moverTarea() exige nota técnica obligatoria al pasar a BLOQUEADO")
    void moverTarea_ABloqueadoSinNota_LanzaReglaNegocio() {
        TareaMovimientoDTO dto = new TareaMovimientoDTO(50L, 3L, "   ");
        when(tareaRepository.findById(50L)).thenReturn(Optional.of(tareaExistente));
        when(faseRepository.findById(3L)).thenReturn(Optional.of(faseBloqueado));

        assertThatThrownBy(() -> tableroService.moverTarea(dto, alumnoResponsable))
                .isInstanceOf(ReglaNegocioException.class);

        verify(seguimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("moverTarea() exige nota técnica obligatoria al pasar a FINALIZADO")
    void moverTarea_AFinalizadoSinNota_LanzaReglaNegocio() {
        TareaMovimientoDTO dto = new TareaMovimientoDTO(50L, 4L, null);
        when(tareaRepository.findById(50L)).thenReturn(Optional.of(tareaExistente));
        when(faseRepository.findById(4L)).thenReturn(Optional.of(faseFinalizado));

        assertThatThrownBy(() -> tableroService.moverTarea(dto, alumnoResponsable))
                .isInstanceOf(ReglaNegocioException.class);

        verify(seguimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("moverTarea() guarda el seguimiento al pasar a BLOQUEADO con nota válida")
    void moverTarea_ABloqueadoConNota_GuardaSeguimiento() {
        TareaMovimientoDTO dto = new TareaMovimientoDTO(50L, 3L, "Falta abrir puerto 3306 en AlmaLinux");
        when(tareaRepository.findById(50L)).thenReturn(Optional.of(tareaExistente));
        when(faseRepository.findById(3L)).thenReturn(Optional.of(faseBloqueado));

        TareaKanbanDTO resultado = tableroService.moverTarea(dto, alumnoResponsable);

        assertThat(resultado.fase()).isEqualTo("BLOQUEADO");
        verify(seguimientoRepository).save(any(Seguimiento.class));
    }

    @Test
    @DisplayName("eliminarTarea() bloquea el borrado a un alumno que no es el creador")
    void eliminarTarea_AlumnoNoCreador_LanzaOperacionNoPermitida() {
        when(tareaRepository.findById(50L)).thenReturn(Optional.of(tareaExistente));

        assertThatThrownBy(() -> tableroService.eliminarTarea(50L, alumnoResponsable))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verify(tareaRepository, never()).delete(any());
    }

    @Test
    @DisplayName("eliminarTarea() permite borrar al creador de la tarea")
    void eliminarTarea_Creador_EliminaCorrectamente() {
        when(tareaRepository.findById(50L)).thenReturn(Optional.of(tareaExistente));

        tableroService.eliminarTarea(50L, alumnoCreador);

        verify(tareaRepository).delete(tareaExistente);
    }

    @Test
    @DisplayName("eliminarTarea() rechaza a un PROFESOR (modo solo lectura)")
    void eliminarTarea_Profesor_LanzaOperacionNoPermitida() {
        assertThatThrownBy(() -> tableroService.eliminarTarea(50L, profesor))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verifyNoInteractions(tareaRepository);
    }
}