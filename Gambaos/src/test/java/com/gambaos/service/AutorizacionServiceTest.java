package com.gambaos.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gambaos.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AutorizacionServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AutorizacionService autorizacionService;

    @Test
    void puedeVerTablero_CuandoUsuarioPerteneceAlEquipo_DevuelveTrue() {
        Long usuarioId = 1L;
        Long equipoId = 10L;
        when(usuarioRepository.existsByIdAndEquipo_Id(usuarioId, equipoId)).thenReturn(true);

        boolean resultado = autorizacionService.puedeVerTablero(usuarioId, equipoId);

        assertTrue(resultado);
        verify(usuarioRepository).existsByIdAndEquipo_Id(usuarioId, equipoId);
    }

    @Test
    void puedeVerTablero_CuandoUsuarioNoPerteneceAlEquipo_DevuelveFalse() {
        Long usuarioId = 1L;
        Long equipoId = 99L;
        when(usuarioRepository.existsByIdAndEquipo_Id(usuarioId, equipoId)).thenReturn(false);

        boolean resultado = autorizacionService.puedeVerTablero(usuarioId, equipoId);

        assertFalse(resultado);
        verify(usuarioRepository).existsByIdAndEquipo_Id(usuarioId, equipoId);
    }
}