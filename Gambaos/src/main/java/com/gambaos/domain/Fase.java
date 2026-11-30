package com.gambaos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "fases")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Fase {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "id_fase")
	    private Long id;

	    @Column(nullable = false, unique = true, length = 50)
	    private String nombre;

	    @Column(nullable = false)
	    private Integer orden;

	    public Fase(String nombre, Integer orden) {
	        this.nombre = nombre;
	        this.orden = orden;
	    }

	    @Override
	    public boolean equals(Object o) {
	        if (this == o) return true;
	        if (!(o instanceof Fase)) return false;
	        Fase that = (Fase) o;
	        return id != null && id.equals(that.getId());
	    }

	    @Override
	    public int hashCode() {
	        return Fase.class.hashCode();
	    }
	}

