package com.gambaos.domain;

import com.gambaos.domain.keys.SolucionId;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "soluciones")
@Getter
@Setter
@ToString(exclude = {"equipo", "reto"})
@NoArgsConstructor
public class Solucion {
	   @EmbeddedId
	    private SolucionId id = new SolucionId();

	    @ManyToOne(fetch = FetchType.LAZY, optional = false)
	    @MapsId("idEquipo")
	    @JoinColumn(name = "id_equipo")
	    private Equipo equipo;

	    @ManyToOne(fetch = FetchType.LAZY, optional = false)
	    @MapsId("idReto")
	    @JoinColumn(name = "id_reto")
	    private Reto reto;

	    @Column(name = "repositorio_url", length = 255)
	    private String repositorioUrl;

	    public Solucion(Equipo equipo, Reto reto, String repositorioUrl) {
	        this.equipo = equipo;
	        this.reto = reto;
	        this.repositorioUrl = repositorioUrl;
	        this.id = new SolucionId(equipo.getId(), reto.getId());
	    }

	    @Override
	    public boolean equals(Object o) {
	        if (this == o) return true;
	        if (!(o instanceof Solucion)) return false;
	        Solucion that = (Solucion) o;
	        return id != null && id.getIdEquipo() != null && id.getIdReto() != null
	                && id.equals(that.getId());
	    }

	    @Override
	    public int hashCode() {
	        return Solucion.class.hashCode();
	    }
	}