package com.gambaos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gambaos.domain.Equipo;
import com.gambaos.domain.Solucion;
import com.gambaos.domain.Usuario;
import com.gambaos.domain.enums.RolUsuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // ---------- Login con Google ----------

    // Usuario por su correo
    Optional<Usuario> findByEmailIgnoreCase(String email);

    // Si ya existe un usuario con ese correo
    boolean existsByEmailIgnoreCase(String email);
    
 // En UsuarioRepository
    boolean existsByIdAndEquipo_Id(Long usuarioId, Long equipoId);

    // ---------- Búsquedas ----------

    // Usuarios por rol
    List<Usuario> findByRol(RolUsuario rol);

    // Buscar usuarios por parte del nombre
    List<Usuario> findByNombreContainingIgnoreCase(String nombre);

    // ---------- Por equipo ----------

    // Miembros de un equipo
    List<Usuario> findByEquipo(Equipo equipo);

    // Miembros de un equipo, ordenados por nombre
    List<Usuario> findByEquipoOrderByNombreAsc(Equipo equipo);

    // Miembros de un equipo, pasando solo su id
    List<Usuario> findByEquipo_Id(Long equipoId);

    // Miembros de un equipo con un rol concreto
    List<Usuario> findByEquipoAndRol(Equipo equipo, RolUsuario rol);

    // Usuarios sin equipo con un rol (alumnos recién dados de alta)
    List<Usuario> findByEquipoIsNullAndRol(RolUsuario rol);

    // ---------- Reparto de tareas en un tablero ----------

    // Miembros de un equipo que aún no tienen ninguna tarea asignada en un tablero
    @Query("""
        SELECT u FROM Usuario u
        WHERE u.equipo = :equipo
          AND NOT EXISTS (
              SELECT t FROM Tarea t
              WHERE t.responsable = u AND t.solucion = :solucion
          )
        """)
    List<Usuario> findSinTareasEnSolucion(@Param("equipo") Equipo equipo,
                                          @Param("solucion") Solucion solucion);

    // Miembros del equipo ordenados por número de tareas asignadas en un tablero
    @Query("""
        SELECT u FROM Usuario u
        LEFT JOIN Tarea t ON t.responsable = u AND t.solucion = :solucion
        WHERE u.equipo = :equipo
        GROUP BY u
        ORDER BY COUNT(t) ASC, u.nombre ASC
        """)
    List<Usuario> findEquipoPorCargaDeTrabajo(@Param("equipo") Equipo equipo,
                                              @Param("solucion") Solucion solucion);
}