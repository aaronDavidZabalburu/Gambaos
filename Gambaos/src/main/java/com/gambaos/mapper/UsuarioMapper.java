package com.gambaos.mapper;

import com.gambaos.domain.Usuario;
import com.gambaos.dto.response.UsuarioPublicoDTO;

public class UsuarioMapper {
	
	private UsuarioMapper() {}

	public static UsuarioPublicoDTO toPublicoDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        return new UsuarioPublicoDTO(
            usuario.getId(),
            usuario.getUsername(),
            usuario.getNombre(),
            usuario.getAvatarUrl()
        );
    }
}
