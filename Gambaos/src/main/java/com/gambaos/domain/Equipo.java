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
@Table(name = "equipos")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Equipo {
	
	@Id
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_equipo")
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    public Equipo(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipo)) return false;
        Equipo that = (Equipo) o;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return Equipo.class.hashCode();
    }

}
