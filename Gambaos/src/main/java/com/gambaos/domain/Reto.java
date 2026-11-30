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
@Table(name = "retos")
@Getter
@Setter
@ToString
@NoArgsConstructor

public class Reto {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "id_reto")
	    private Long id;

	    @Column(nullable = false, length = 150)
	    private String titulo;

	    @Column(nullable = false, columnDefinition = "TEXT")
	    private String descripcion;

	    public Reto(String titulo, String descripcion) {
	        this.titulo = titulo;
	        this.descripcion = descripcion;
	    }

	    @Override
	    public boolean equals(Object o) {
	        if (this == o) return true;
	        if (!(o instanceof Reto)) return false;
	        Reto that = (Reto) o;
	        return id != null && id.equals(that.getId());
	    }

	    @Override
	    public int hashCode() {
	        return Reto.class.hashCode();
	    }
	
}
