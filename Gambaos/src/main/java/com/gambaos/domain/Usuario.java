package com.gambaos.domain;

import com.gambaos.domain.enums.RolUsuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Usuario {
	  
		@Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "id_usuario")
	    private Long id;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "id_equipo")
	    @ToString.Exclude
	    private Equipo equipo;

	    @Column(nullable = false, length = 100)
	    private String nombre;

	    @Column(nullable = false, unique = true, length = 150)
	    private String email;

	    @Column(length = 255)
	    @ToString.Exclude
	    private String password;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false, length = 20)
	    private RolUsuario rol;
	    
	    @Column(name = "avatar_url", length = 4096)
	    private String avatarUrl;

	    public Usuario(Equipo equipo, String nombre, String email, String password, RolUsuario rol) {
	        this.equipo = equipo;
	        this.nombre = nombre;
	        this.email = email;
	        this.password = password;
	        this.rol = rol;
	    }

	    @Override
	    public boolean equals(Object o) {
	        if (this == o) return true;
	        if (!(o instanceof Usuario)) return false;
	        Usuario that = (Usuario) o;
	        return id != null && id.equals(that.getId());
	    }

	    @Override
	    public int hashCode() {
	        return Usuario.class.hashCode();
	    }
}
