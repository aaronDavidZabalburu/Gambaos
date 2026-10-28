package com.gambaos.domain.keys;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class SolucionId  implements Serializable{
 
	@Column(name = "id_equipo")
    private Long idEquipo;

    @Column(name = "id_reto")
    private Long idReto;

public SolucionId() {}

public SolucionId(Long idEquipo, Long idReto) {
	this.idEquipo = idEquipo;
    this.idReto = idReto;
}

public Long getidEquipo() { return idEquipo; }
public void setidEquipo(Long idEquipo) { this.idEquipo = idEquipo; }

public Long getidReto() { return idReto; }
public void setidReto(Long idReto) { this.idReto = idReto; }

@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    SolucionId that = (SolucionId) o;
    return Objects.equals(idEquipo, that.idEquipo) && Objects.equals(idReto, that.idReto);
}

@Override
public int hashCode() {
    return Objects.hash(idEquipo, idReto);
}
}