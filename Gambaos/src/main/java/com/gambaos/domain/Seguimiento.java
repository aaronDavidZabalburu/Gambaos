package com.gambaos.domain;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "seguimientos")
@Getter
@Setter
@ToString(exclude = {"tarea", "fase"})
@NoArgsConstructor
public class Seguimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_seguimiento")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tarea", nullable = false)
    private Tarea tarea;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_fase", nullable = false)
    private Fase fase;

   
    @Column(name = "fecha_entrada", nullable = false)
    private LocalDateTime fechaEntrada;


    @Column(name = "nota_bloqueo", columnDefinition = "TEXT")
    private String notaBloqueo;

    public Seguimiento(Tarea tarea, Fase fase, String notaBloqueo) {
        this.tarea = tarea;
        this.fase = fase;
        this.notaBloqueo = notaBloqueo;
        this.fechaEntrada = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Seguimiento)) return false;
        Seguimiento that = (Seguimiento) o;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return Seguimiento.class.hashCode();
    }
}