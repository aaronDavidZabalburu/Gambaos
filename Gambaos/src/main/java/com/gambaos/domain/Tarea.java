package com.gambaos.domain;

import java.util.ArrayList;
import java.util.List;

import com.gambaos.domain.enums.PrioridadTarea;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "tareas")
@Getter
@Setter
@ToString(exclude = { "solucion", "creador", "responsable", "seguimientos" })
@NoArgsConstructor
public class Tarea {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_tarea")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumns({ @JoinColumn(name = "id_equipo", referencedColumnName = "id_equipo", nullable = false),
			@JoinColumn(name = "id_reto", referencedColumnName = "id_reto", nullable = false) })
	private Solucion solucion;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "creador_id", nullable = false)
	private Usuario creador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "responsable_id", nullable = false)
	private Usuario responsable;

	@Column(nullable = false, length = 150)
	private String titulo;

	@Column(columnDefinition = "TEXT")
	private String descripcion;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private PrioridadTarea prioridad;

	@OneToMany(mappedBy = "tarea", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("fechaEntrada DESC")
	private List<Seguimiento> seguimientos = new ArrayList<>();

	public Tarea(Solucion solucion, Usuario creador, Usuario responsable, String titulo, String descripcion,
			PrioridadTarea prioridad) {
		this.solucion = solucion;
		this.creador = creador;
		this.responsable = responsable;
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.prioridad = prioridad;
	}

	/*
	 * Hibernate que no intente crear ni buscar una columna en la base 
	 * de datos para este dato; es un valor calculado al vuelo en la memoria de Java 
	 * 
	 * */
	@Transient 
	public Fase getFaseActual() {
		return seguimientos.isEmpty() ? null : seguimientos.get(0).getFase();
	}
	
	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof Tarea))
			return false;
		Tarea that = (Tarea) o;
		return id != null && id.equals(that.getId());
	}

	@Override
	public int hashCode() {
		return Tarea.class.hashCode();
	}
}
