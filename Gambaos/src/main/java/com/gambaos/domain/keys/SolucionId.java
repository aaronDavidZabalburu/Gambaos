package com.gambaos.domain.keys;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class SolucionId  implements Serializable{
 
@Column(name = "equipo_id")
private Long equipoId;

@Column(name = "reto_id")
private Long retoId;

public SolucionId() {}

public SolucionId(Long equipoId, Long retoId) {
	this.equipoId = equipoId;
	this.retoId = retoId;
}

public Long getEquipoId() { return equipoId; }
public void setEquipoId(Long equipoId) { this.equipoId = equipoId; }

public Long getRetoId() { return retoId; }
public void setRetoId(Long retoId) { this.retoId = retoId; }

@Override
}