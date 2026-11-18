package com.gambaos.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Fase;
import com.gambaos.domain.Reto;
import com.gambaos.domain.Solucion;
import com.gambaos.repository.EquipoRepository;
import com.gambaos.repository.FaseRepository;
import com.gambaos.repository.RetoRepository;
import com.gambaos.repository.SolucionRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final FaseRepository faseRepository;
    private final EquipoRepository equipoRepository;
    private final RetoRepository retoRepository;
    private final SolucionRepository solucionRepository;

    public DataInitializer(FaseRepository faseRepository, 
                           EquipoRepository equipoRepository, 
                           RetoRepository retoRepository, 
                           SolucionRepository solucionRepository) {
        this.faseRepository = faseRepository;
        this.equipoRepository = equipoRepository;
        this.retoRepository = retoRepository;
        this.solucionRepository = solucionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        
        // 1. Inicializar las 4 Fases maestras del Kanban (Solo si la BD está vacía)
        if (faseRepository.count() == 0) {
            faseRepository.save(new Fase("PENDIENTE", 1));
            faseRepository.save(new Fase("EN PROCESO", 2));
            faseRepository.save(new Fase("BLOQUEADO", 3));
            faseRepository.save(new Fase("FINALIZADO", 4));
            System.out.println("[GAMBAOS] Fases maestras Kanban inicializadas.");
        }

        // 2. Crear un Equipo base para poder testear (Si no existe)
        Equipo equipoPrueba = equipoRepository.findByNombreIgnoreCase("DAW2-Gambaos")
                .orElseGet(() -> {
                    Equipo nuevoEquipo = new Equipo("DAW2-Gambaos");
                    System.out.println("[GAMBAOS] Equipo de prueba inicializado.");
                    return equipoRepository.save(nuevoEquipo);
                });

        // 3. Crear un Reto de prueba
        Reto retoPrueba;
        if (retoRepository.count() == 0) {
            retoPrueba = new Reto("Reto 03: Mapeando el Caos", 
                                  "Desarrollo de un MVP de aplicación web tipo Kanban bajo metodología ETHAZI.");
            retoPrueba = retoRepository.save(retoPrueba);
            System.out.println("[GAMBAOS] Reto inicializado.");
        } else {
            retoPrueba = retoRepository.findAll().get(0);
        }

        // 4. Crear el tablero cruzando el Equipo y el Reto en la tabla Solucion
        if (solucionRepository.count() == 0) {
            Solucion solucionPrueba = new Solucion(equipoPrueba, retoPrueba, "https://github.com/zabalburu/gambaos");
            solucionRepository.save(solucionPrueba);
            System.out.println("[GAMBAOS] Tablero (Solución) generado correctamente.");
        }
        
        System.out.println("[GAMBAOS] ¡Carga de datos lista! Arrancando MVP...");
    }
}