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

public interface UsuarioRepository extends JpaRepository<Usuario,Long> {

	//Encontrar un Usuario por su correo
	Optional<Usuario> findByEmailIgnoreCase(String email);
	
	//Encontrar un usuario segun su rol
	List<Usuario>findByRol(RolUsuario rol);
	
	//Encontrar un Usuario segun su equipo
	List<Usuario>findByEquipo(Equipo equipo);
	
	//Encontrar un Usuario segun su nombre
	Optional<Usuario>findByUsuario(String usuario);
	
	//Encontrar un usuario segun su Email
	boolean existsByEmailIgnoreCase(String email);
	
	//Encontrar equipo en orden ascendente
	List<Usuario>findByEquipoOrderByNombreAsc(Equipo equipo);
	
	//Encontrar un equipo por su ID
	List<Usuario>findByEquipoId(Long equipoId);
	
	//Encontrar por Equipo y Rol
	List<Usuario>findByEquipoAndRol(Equipo equipo,RolUsuario rol);
	
	//Miembros de un equipo que aún no tienen ninguna tarea asignada en un tablero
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
	
	
	
	//Miembros del equipo ordenados por número de tareas asignadas en un tablero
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
