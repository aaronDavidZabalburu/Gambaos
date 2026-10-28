package com.gambaos.domain;

import com.gambaos.domain.keys.SolucionId;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "soluciones")
public class Solucion {
	@EmbeddedId
    private SolucionId id = new SolucionId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idTarea")
    @JoinColumn(name = "id_tarea")
    private Tarea tarea;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idUsuario")
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    private String respuesta;

    public Solucion() {
    }

    public Solucion(Tarea tarea, Usuario usuario, String respuesta) {
        this.tarea = tarea;
        this.usuario = usuario;
        this.respuesta = respuesta;
        if (tarea != null && usuario != null) {
            this.id = new SolucionId(tarea.getId(), usuario.getId());
        }
    }

    // Getters y Setters
    public SolucionId getId() { return id; }
    public void setId(SolucionId id) { this.id = id; }

    public Tarea getTarea() { return tarea; }
    public void setTarea(Tarea tarea) { this.tarea = tarea; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getRespuesta() { return respuesta; }
    public void setRespuesta(String respuesta) { this.respuesta = respuesta; }
}

}
