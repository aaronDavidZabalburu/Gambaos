package com.gambaos.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Fase;
import com.gambaos.domain.Reto;
import com.gambaos.domain.Seguimiento;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Tarea;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.PrioridadTarea;
import com.gambaos.domain.enums.RolUsuario;
import com.gambaos.repository.EquipoRepository;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.RetoRepository;
import com.gambaos.repository.SeguimientoRepository;
import com.gambaos.repository.SolucionRepository;
import com.gambaos.repository.TareaRepository;
import com.gambaos.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final FaseRepository faseRepository;
    private final EquipoRepository equipoRepository;
    private final RetoRepository retoRepository;
    private final SolucionRepository solucionRepository;
    private final UsuarioRepository usuarioRepository;
    private final TareaRepository tareaRepository;
    private final SeguimientoRepository seguimientoRepository;
    private final Environment environment;

    public DataInitializer(FaseRepository faseRepository,
                           EquipoRepository equipoRepository,
                           RetoRepository retoRepository,
                           SolucionRepository solucionRepository,
                           UsuarioRepository usuarioRepository,
                           TareaRepository tareaRepository,
                           SeguimientoRepository seguimientoRepository,
                           Environment environment) {
        this.faseRepository = faseRepository;
        this.equipoRepository = equipoRepository;
        this.retoRepository = retoRepository;
        this.solucionRepository = solucionRepository;
        this.usuarioRepository = usuarioRepository;
        this.tareaRepository = tareaRepository;
        this.seguimientoRepository = seguimientoRepository;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Fases maestras del Kanban (siempre en todos los perfiles)
        Fase fPendiente = obtenerOCrearFase("PENDIENTE", 1);
        Fase fProceso = obtenerOCrearFase("EN PROCESO", 2);
        Fase fBloqueado = obtenerOCrearFase("BLOQUEADO", 3);
        Fase fFinalizado = obtenerOCrearFase("FINALIZADO", 4);

        // 2. Equipo base
        Equipo equipoPrueba = equipoRepository.findByNombreIgnoreCase("DAW2-Gambaos")
                .orElseGet(() -> equipoRepository.save(new Equipo("DAW2-Gambaos")));

        // 3. Reto base
        Reto retoPrueba = retoRepository.findByTituloIgnoreCase("Reto 03: Mapeando el Caos")
                .orElseGet(() -> retoRepository.save(new Reto(
                        "Reto 03: Mapeando el Caos",
                        "Desarrollo de un MVP de aplicación web tipo Kanban bajo metodología ETHAZI.")));

        // 4. Solución (Tablero)
        Solucion solucionPrueba = solucionRepository.findByEquipoAndReto(equipoPrueba, retoPrueba)
                .orElseGet(() -> solucionRepository.save(
                        new Solucion(equipoPrueba, retoPrueba, "https://github.com/zabalburu/gambaos")));

        // 5. Datos semilla SOLO para desarrollo local (evita el UPDATE manual en H2)
        boolean esDev = Arrays.asList(environment.getActiveProfiles()).contains("dev");
        if (esDev) {
            cargarDatosDemoDev(equipoPrueba, solucionPrueba, fPendiente, fProceso, fBloqueado, fFinalizado);
        }

        System.out.println("[GAMBAOS] Inicialización completada.");
    }

    private Fase obtenerOCrearFase(String nombre, int orden) {
        return faseRepository.findByNombreIgnoreCase(nombre)
                .orElseGet(() -> faseRepository.save(new Fase(nombre, orden)));
    }

    private void cargarDatosDemoDev(Equipo equipo, Solucion solucion,
                                    Fase fPendiente, Fase fProceso, Fase fBloqueado, Fase fFinalizado) {

        // Añade aquí los correos reales @zabalburu.org del equipo para entrar directos sin SQL manual
        List<String> correosEquipo = List.of(
                "aarondavid.marrero.vargas@zabalburu.org",
        		"inezm.wojciechowska@zabalburu.org",
                "david.duque.molina@zabalburu.org",
                "irati.perez.ibarrola@zabalburu.org"
        );

        Usuario principal = null;
        for (String email : correosEquipo) {
            Usuario u = usuarioRepository.findByEmailIgnoreCase(email)
                    .orElseGet(() -> usuarioRepository.save(
                            new Usuario(equipo, email.split("@")[0], email, null, RolUsuario.ALUMNO)));
            if (principal == null) {
                principal = u;
            }
        }

        if (principal != null && tareaRepository.count() == 0) {
            crearTareaDemo(solucion, principal, "Corregir fases y script.js del tablero",
                    "Alinear modal-tarea.html y tablero.html con PENDIENTE, EN PROCESO, BLOQUEADO y FINALIZADO.",
                    PrioridadTarea.ALTA, fPendiente, null);

            crearTareaDemo(solucion, principal, "Implementar edición completa en TableroService",
                    "Permitir editar título, descripción, prioridad y responsable además de la fase.",
                    PrioridadTarea.MEDIA, fProceso, null);

            crearTareaDemo(solucion, principal, "Desplegar MySQL compartido en AlmaLinux",
                    "Levantar docker-compose.yml y abrir puerto 3306 en firewalld.",
                    PrioridadTarea.ALTA, fBloqueado, "Pendiente confirmar IP estática y permisos de Docker en el servidor del aula.");

            crearTareaDemo(solucion, principal, "Configurar OAuth2 Google con dominio @zabalburu.org",
                    "Validación de dominio y alta JIT en CustomOAuth2UserService.",
                    PrioridadTarea.BAJA, fFinalizado, "Verificado login de los 4 miembros del equipo en Google Cloud.");
        }
    }

    private void crearTareaDemo(Solucion solucion, Usuario usuario, String titulo, String descripcion,
                                PrioridadTarea prioridad, Fase fase, String nota) {
        Tarea tarea = tareaRepository.save(new Tarea(solucion, usuario, usuario, titulo, descripcion, prioridad));
        seguimientoRepository.save(new Seguimiento(tarea, fase, nota));
    }
}