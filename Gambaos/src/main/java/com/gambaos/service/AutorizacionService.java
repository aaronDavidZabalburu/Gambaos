package com.gambaos.service;

import org.springframework.stereotype.Service;

import com.gambaos.repository.UsuarioRepository;



@Service
public class AutorizacionService { 

	 private final UsuarioRepository usuarioRepository;

	    public AutorizacionService(UsuarioRepository usuarioRepository) {
	        this.usuarioRepository = usuarioRepository;
	    }

	    public boolean puedeVerTablero(Long usuarioId, Long equipoId) {
	        return usuarioRepository.existsByIdAndEquipo_Id(usuarioId, equipoId);
	    }
	}


