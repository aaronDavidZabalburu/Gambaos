package com.gambaos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Fase;
import com.gambaos.domain.Reto;
import com.gambaos.domain.Seguimiento;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;
import com.gambaos.domain.enums.RolUsuario;

@DataJpaTest
@DisplayName("SeguimientoRepository")
class SeguimientoRepositoryTest {

    @Autowired
    private SeguimientoRepository seguimientoRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Solucion solucion;
    private Usuario usuario;
    private Fase fasePendiente;
    private Fase faseProceso;
    private Fase faseBloqueado;
    private Tarea tarea;

    @BeforeEach
    void setUp() {
        Equipo equipo = entityManager.persist(new Equipo("Equipo Test"));
        Reto reto = entityManager.persist(new Reto("Reto Test", "Descripción de prueba"));
        solucion = entityManager.persist(new Solucion(equipo, reto, "https://github.com/zabalburu/test"));

        usuario = entityManager.persist(
                new Usuario(equipo, "Alumno Test", "alumno@zabalburu.org", null, RolUsuario.ALUMNO));

        fasePendiente = entityManager.persist(new Fase("PENDIENTE", 1));
        faseProceso = entityManager.persist(new Fase("EN PROCESO", 2));
        faseBloqueado = entityManager.persist(new Fase("BLOQUEADO", 3));

        tarea = entityManager.persist(
                new Tarea(solucion, usuario, usuario, "Tarea Principal", "Detalle", PrioridadTarea.ALTA));

        entityManager.flush();
    }

    private Seguimiento persistirSeguimiento(Tarea t, Fase f, LocalDateTime fecha, String nota) {
        Seguimiento s = new Seguimiento(t, f, nota);
        s.setFechaEntrada(fecha);
        return entityManager.persist(s);
    }

    @Test
    @DisplayName("findByTareaOrderByFechaEntradaDesc() ordena del más reciente al más antiguo")
    void shouldReturnSeguimientosOrderedByFechaEntradaDesc() {
        LocalDateTime ahora = LocalDateTime.of(2026, 11, 25, 10, 0);

        Seguimiento sAntiguo = persistirSeguimiento(tarea, fasePendiente, ahora.minusDays(2), null);
        Seguimiento sEnmedio = persistirSeguimiento(tarea, faseProceso, ahora.minusDays(1), null);
        Seguimiento sAhora = persistirSeguimiento(tarea, faseBloqueado, ahora, "Bloqueo de prueba");
        entityManager.flush();

        List<Seguimiento> resultado = seguimientoRepository.findByTareaOrderByFechaEntradaDesc(tarea);

        assertThat(resultado)
                .hasSize(3)
                .containsExactly(sAhora, sEnmedio, sAntiguo);
    }

    @Test
    @DisplayName("findFirstByTareaOrderByFechaEntradaDescIdDesc() devuelve el más reciente y desempata por ID")
    void shouldReturnFirstSeguimientoAndBreakTieById() {
        LocalDateTime mismaFecha = LocalDateTime.of(2026, 11, 25, 10, 0);

        persistirSeguimiento(tarea, fasePendiente, mismaFecha.minusDays(2), null);
        persistirSeguimiento(tarea, faseProceso, mismaFecha, null);
        Seguimiento masRecientePorId = persistirSeguimiento(tarea, faseBloqueado, mismaFecha, "Último insertado");
        entityManager.flush();

        Optional<Seguimiento> resultado = seguimientoRepository
                .findFirstByTareaOrderByFechaEntradaDescIdDesc(tarea);

        assertThat(resultado)
                .isPresent()
                .contains(masRecientePorId);
    }

    @Test
    @DisplayName("findByTareaAndFase_NombreOrderByFechaEntradaDesc() filtra por tarea y nombre de fase")
    void shouldReturnSeguimientosByTareaAndFaseNombreOrderedDesc() {
        Tarea otraTarea = entityManager.persist(
                new Tarea(solucion, usuario, usuario, "Otra Tarea", "Detalle", PrioridadTarea.BAJA));

        LocalDateTime ahora = LocalDateTime.of(2026, 11, 25, 10, 0);

        Seguimiento sAntiguo = persistirSeguimiento(tarea, faseBloqueado, ahora.minusDays(2), "Bloqueo 1");
        Seguimiento sReciente = persistirSeguimiento(tarea, faseBloqueado, ahora, "Bloqueo 2");
        Seguimiento sOtraFase = persistirSeguimiento(tarea, faseProceso, ahora.minusDays(1), null);
        Seguimiento sOtraTarea = persistirSeguimiento(otraTarea, faseBloqueado, ahora, "Otro bloqueo");
        entityManager.flush();

        List<Seguimiento> resultado = seguimientoRepository
                .findByTareaAndFase_NombreOrderByFechaEntradaDesc(tarea, "BLOQUEADO");

        assertThat(resultado)
                .hasSize(2)
                .containsExactly(sReciente, sAntiguo)
                .doesNotContain(sOtraFase, sOtraTarea);
    }

    @Test
    @DisplayName("countByTareaAndFase_Nombre() cuenta únicamente los seguimientos de esa tarea y fase")
    void shouldCountByTareaAndFaseNombre() {
        Tarea otraTarea = entityManager.persist(
                new Tarea(solucion, usuario, usuario, "Otra Tarea", "Detalle", PrioridadTarea.MEDIA));

        LocalDateTime ahora = LocalDateTime.of(2026, 11, 25, 10, 0);

        persistirSeguimiento(tarea, fasePendiente, ahora.minusDays(3), null);
        persistirSeguimiento(tarea, fasePendiente, ahora.minusDays(1), null);
        persistirSeguimiento(tarea, faseProceso, ahora, null);
        persistirSeguimiento(otraTarea, fasePendiente, ahora, null);
        entityManager.flush();

        long total = seguimientoRepository.countByTareaAndFase_Nombre(tarea, "PENDIENTE");

        assertThat(total).isEqualTo(2L);
    }

    @Test
    @DisplayName("findTop10ByTarea_SolucionOrderByFechaEntradaDesc() limita a los 10 últimos del tablero")
    void shouldReturnTop10SeguimientosBySolucionOrderedDesc() {
        Equipo otroEquipo = entityManager.persist(new Equipo("Otro Equipo"));
        Solucion otraSolucion = entityManager.persist(
                new Solucion(otroEquipo, solucion.getReto(), "https://github.com/zabalburu/otro"));
        Tarea tareaAjena = entityManager.persist(
                new Tarea(otraSolucion, usuario, usuario, "Tarea Ajena", "Detalle", PrioridadTarea.MEDIA));

        LocalDateTime ahora = LocalDateTime.of(2026, 11, 25, 10, 0);

        List<Seguimiento> creados = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            creados.add(persistirSeguimiento(tarea, faseProceso, ahora.minusDays(i), null));
        }

        Seguimiento sOtraSolucion = persistirSeguimiento(tareaAjena, faseProceso, ahora, null);
        entityManager.flush();

        List<Seguimiento> resultado = seguimientoRepository
                .findTop10ByTarea_SolucionOrderByFechaEntradaDesc(solucion);

        assertThat(resultado)
                .hasSize(10)
                .containsExactlyElementsOf(creados.subList(0, 10))
                .doesNotContain(creados.get(10), creados.get(11), sOtraSolucion);
    }
}