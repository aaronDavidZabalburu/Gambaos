package com.gambaos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.gambaos.domain.Seguimiento;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;

@DataJpaTest
@DisplayName("SeguimientoRepository")
public class SeguimientoRepositoryTest {
	@Autowired
    private SeguimientoRepository seguimientoRepository;
	
	@Autowired
    private TestEntityManager entityManager;
	
	@Test
    @DisplayName("findByTareaOrderByFechaDesc() ordena los seguimientos de una tarea por fecha de manera descendente")
    void shouldReturnSeguimientosOrderedByFechaDescForGivenTarea() {
		Tarea tarea = new Tarea();
		tarea = entityManager.persist(tarea);//guarda las entidades en la base de datos
		
		LocalDateTime ahora = LocalDateTime();
		
		Seguimiento sAntiguo = new Seguimiento();
        sAntiguo.setTarea(tarea);
        sAntiguo.setFecha(ahora.minusDays(2)); // 2 días
        
        Seguimiento sEnmedio = new Seguimiento();
        sEnmedio.setTarea(tarea);
        sEnmedio.setFecha(ahora.minusDays(1)); // 1 día
        
        Seguimiento sAhora = new Seguimiento();
        sAhora.setTarea(tarea);
        sAhora.setFecha(ahora); // ahora
        
        entityManager.persist(sAntiguo);
        entityManager.persist(sEnmedio);
        entityManager.persist(sAhora);
        
        List<Seguimiento> resultado = seguimientoRepository.findByTareaOrderByFechaDesc(tarea);

        assertThat(resultado)
                .hasSize(3) //porque hay tres ahora, del el medio, y el antiguo
                .containsExactly(sAhora, sEnmedio, sAntiguo);
		
    }
	
	@Test
    @DisplayName("findFirstByTareaOrderByFechaDesc() retorna únicamente el primer y más reciente seguimiento de una tarea")
    void shouldReturnFirstSeguimientoOrderedByFechaDesc() {
		Tarea tarea = new Tarea();
		tarea = entityManager.persist(tarea);//guarda las entidades en la base de datos
		
		LocalDateTime ahora = LocalDateTime();
		
		Seguimiento sAntiguo = new Seguimiento();
        sAntiguo.setTarea(tarea);
        sAntiguo.setFecha(ahora.minusDays(4)); // 4 días
        
        Seguimiento sAhora = new Seguimiento();
        sAhora.setTarea(tarea);
        sAhora.setFecha(ahora); // ahora
        
        Seguimiento sEnmedio = new Seguimiento();
        sEnmedio.setTarea(tarea);
        sEnmedio.setFecha(ahora.minusDays(2)); // 2 día
        
        Seguimiento sAhora = new Seguimiento();
        sAhora.setTarea(tarea);
        sAhora.setFecha(ahora); // ahora
        
        entityManager.persist(sAntiguo);
        entityManager.persist(sEnmedio);
        entityManager.persist(sAhora);
        
        entityManager.flush();//fuerza el envio de las entidades
        
        Optional<Seguimiento> resultado = seguimientoRepository.findFirstByTareaOrderByFechaDesc(tarea);

        assertThat(resultado)
                .isPresent() //porque es el seguimiento mas reciente
                .contains(sAhora);
    }
	
	@Test
    @DisplayName("findByAutor() retorna todos los seguimientos asociados a un usuario autor")
    void shouldReturnSeguimientosByAutor() {
		Usuario autorObjetivo = new Usuario(); //hay que poner autorObjeto en list
        Usuario otroAutor = new Usuario();
        
        autorObjetivo = entityManager.persist(autorObjetivo);
        otroAutor = entityManager.persist(otroAutor);
        
        Tarea tarea = new Tarea();
		tarea = entityManager.persist(tarea);//guarda las entidades en la base de datos
		
		Seguimiento s1 = new Seguimiento();
        s1.setTarea(tarea);
        s1.setAutor(autorObjetivo);

        Seguimiento s2 = new Seguimiento();
        s2.setTarea(tarea);
        s2.setAutor(autorObjetivo);
        
        Seguimiento sOtro = new Seguimiento();
        sOtro.setTarea(tarea);
        sOtro.setAutor(otroAutor);
        
        entityManager.persist(s1);
        entityManager.persist(s2);
        entityManager.persist(sOtro);
        
        List<Seguimiento> resultado = seguimientoRepository.findByAutor(autorObjetivo);

        assertThat(resultado)
                .hasSize(2)
                .containsExactly(s1,s2) //son los que ya estan
                .doesNotContain(sOtro); //para que no se vallan los demas usuarios

    }
	
	@Test
    @DisplayName("findByTareaAndEstadoOrderByFechaDesc() filtra por tarea y estado ordenando descendente por fecha")
    void shouldReturnSeguimientosByTareaAndEstadoOrderedByFechaDesc() {
		Tarea tareaObjetivo = entityManager.persist(new Tarea()); //lo ponemos en list
        Tarea otraTarea = entityManager.persist(new Tarea());

        String estadoFiltro = "EN_PROGRESO"; //lo ponemos en list
        String otroEstado = "FINALIZADO";

        LocalDateTime ahora = LocalDateTime.now();
        
        Seguimiento sAntiguo = new Seguimiento();
        sAntiguo.setTarea(tareaObjetivo);
        sAntiguo.setEstado(estadoFiltro);
        sAntiguo.setFecha(ahora.minusDays(2)); //2 dias
        
        Seguimiento sReciente = new Seguimiento();
        sReciente.setTarea(tareaObjetivo);
        sReciente.setEstado(estadoFiltro);
        sReciente.setFecha(ahora);
        
        Seguimiento sOtroEstado = new Seguimiento();
        sOtroEstado.setTarea(tareaObjetivo);
        sOtroEstado.setEstado(estadoFiltro);
        sOtroEstado.setFecha(ahora.minusDays(1)); //1 dias
        
        Seguimiento sotraTarea = new Seguimiento();
        sotraTarea.setTarea(tareaObjetivo);
        sotraTarea.setEstado(estadoFiltro);
        sotraTarea.setFecha(ahora);
        
        entityManager.persist(sAntiguo);
        entityManager.persist(sReciente);
        entityManager.persist(sOtroEstado);
        entityManager.persist(sotraTarea);
        entityManager.flush();
        
        List<Seguimiento> resultado = seguimientoRepository.findByTareaAndEstadoOrderByFechaDesc(tareaObjetivo, estadoFiltro);

        assertThat(resultado)
                .hasSize(2)
                .containsExactly(sAntiguo,sReciente) //son los que ya estan
                .doesNotContain(sOtroEstado, sotraTarea); //para que no se vallan los demas usuarios
    }
	
	@Test
    @DisplayName("countByTareaAndEstado() cuenta correctamente los seguimientos de una tarea con un estado específico")
    void shouldCountByTareaAndEstado() {
		Tarea tareaObjetivo = entityManager.persist(new Tarea());
        Tarea otraTarea = entityManager.persist(new Tarea());

        String estadoFiltro = "PENDIENTE";
        String otroEstado = "COMPLETADO";
        
        Seguimiento s1 = new Seguimiento();
        s1.setTarea(tareaObjetivo);
        s1.setEstado(estadoFiltro);

        Seguimiento s2 = new Seguimiento();
        s2.setTarea(tareaObjetivo);
        s2.setEstado(estadoFiltro);
        
        Seguimiento sOtroEstado = new Seguimiento();
        sOtroEstado.setTarea(tareaObjetivo);
        sOtroEstado.setEstado(otroEstado);
        
        Seguimiento sOtraTarea = new Seguimiento();
        sOtraTarea.setTarea(otraTarea);
        sOtraTarea.setEstado(estadoFiltro);

        entityManager.persist(s1);
        entityManager.persist(s2);
        entityManager.persist(sOtroEstado);
        entityManager.persist(sOtraTarea);
        entityManager.flush();
        
        long totalCoincidencias = seguimientoRepository.countByTareaAndEstado(tareaObjetivo, estadoFiltro);
        
        assertThat(totalCoincidencias).isEqualTo(2L);//debe ser 2
    }
	
	@Test
    @DisplayName("findTop10ByTarea_SolucionOrderByFechaDesc() retorna como máximo los últimos 10 seguimientos de una solución")
    void shouldReturnTop10SeguimientosBySolucionOrderedByFechaDesc() {
		Solucion solucionObjetivo = entityManager.persist(new Solucion());
        
        Tarea tarea = new Tarea();
        tarea.setSolucion(solucionObjetivo);
        tarea = entityManager.persist(tarea);
        
        Solucion otraSolucion = entityManager.persist(new Solucion());
        Tarea otraTarea = new Tarea();
        otraTarea.setSolucion(otraSolucion);
        otraTarea = entityManager.persist(otraTarea);

        LocalDateTime ahora = LocalDateTime.now();
        
        List<Seguimiento> seguimientosObjetivo = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            Seguimiento s = new Seguimiento();
            s.setTarea(tarea);
            s.setFecha(ahora.minusDays(i)); // i=1 hace 1 día y i=12 el hace 12 días
            entityManager.persist(s);
            seguimientosObjetivo.add(s);
        }
        
        Seguimiento sOtraSolucion = new Seguimiento();
        sOtraSolucion.setTarea(otraTarea);
        sOtraSolucion.setFecha(ahora);
        entityManager.persist(sOtraSolucion);

        entityManager.flush();
        
        List<Seguimiento> resultado = seguimientoRepository.findTop10ByTarea_SolucionOrderByFechaDesc(solucionObjetivo);

        // hace 10 seguimientos
        assertThat(resultado)
                .hasSize(10)
                .containsExactlyElementsOf(seguimientosObjetivo.subList(0, 10))
                .doesNotContain(seguimientosObjetivo.get(10), seguimientosObjetivo.get(11)) // quita los 2 mas antiguos
                .doesNotContain(sOtraSolucion);
    }
}
