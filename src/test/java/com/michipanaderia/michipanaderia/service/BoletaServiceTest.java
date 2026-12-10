package com.michipanaderia.michipanaderia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.michipanaderia.michipanaderia.DTO.BoletaDTO;
import com.michipanaderia.michipanaderia.model.Boleta;
import com.michipanaderia.michipanaderia.model.Local;
import com.michipanaderia.michipanaderia.model.Usuario;
import com.michipanaderia.michipanaderia.repository.BoletaRepository;
import com.michipanaderia.michipanaderia.repository.LocalRepository;
import com.michipanaderia.michipanaderia.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private LocalRepository localRepository;

    @InjectMocks
    private BoletaService boletaService;

    private Usuario usuario;
    private Local local;
    private Boleta boleta;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1);
        usuario.setNombre("Ana");

        local = new Local();
        local.setId(1);
        local.setNombre("Michi Centro");

        boleta = new Boleta();
        boleta.setId(1);
        boleta.setNumeroBoleta("B-0001");
        boleta.setUsuario(usuario);
        boleta.setLocal(local);
    }

    @Test
    void guardarBoleta_numeroRepetido_lanzaExcepcionYNoGuarda() {
        when(boletaRepository.existsByNumeroBoleta("B-0001")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> boletaService.guardarBoleta(boleta));

        assertEquals("¡Ya existe una boleta con ese número!", ex.getMessage());
        verify(boletaRepository, never()).save(any(Boleta.class));
    }

    @Test
    void guardarBoleta_usuarioInexistente_lanzaExcepcion() {
        when(boletaRepository.existsByNumeroBoleta("B-0001")).thenReturn(false);
        when(usuarioRepository.findById(1)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> boletaService.guardarBoleta(boleta));

        assertEquals("¡El usuario indicado no existe!", ex.getMessage());
        verify(boletaRepository, never()).save(any(Boleta.class));
    }

    @Test
    void guardarBoleta_localInexistente_lanzaExcepcion() {
        when(boletaRepository.existsByNumeroBoleta("B-0001")).thenReturn(false);
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(localRepository.findById(1)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> boletaService.guardarBoleta(boleta));

        assertEquals("¡El local indicado no existe!", ex.getMessage());
        verify(boletaRepository, never()).save(any(Boleta.class));
    }

    @Test
    void guardarBoleta_datosValidos_guarda() {
        when(boletaRepository.existsByNumeroBoleta("B-0001")).thenReturn(false);
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(localRepository.findById(1)).thenReturn(Optional.of(local));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        // El cliente solo envía los ids; el servicio debe reemplazarlos por las entidades de la base
        Usuario soloIdUsuario = new Usuario();
        soloIdUsuario.setId(1);
        Local soloIdLocal = new Local();
        soloIdLocal.setId(1);
        Boleta nueva = new Boleta();
        nueva.setNumeroBoleta("B-0001");
        nueva.setUsuario(soloIdUsuario);
        nueva.setLocal(soloIdLocal);

        Boleta guardada = boletaService.guardarBoleta(nueva);

        assertSame(usuario, guardada.getUsuario());
        assertSame(local, guardada.getLocal());
        assertEquals("Ana", guardada.getUsuario().getNombre());
        assertEquals("Michi Centro", guardada.getLocal().getNombre());
        verify(boletaRepository).save(nueva);
    }

    @Test
    void buscarPorId_existente_devuelveDTOConNombreDeUsuarioYLocal() {
        when(boletaRepository.findById(1)).thenReturn(Optional.of(boleta));

        BoletaDTO dto = boletaService.buscarPorId(1);

        assertEquals("B-0001", dto.getNumeroBoleta());
        assertEquals("Ana", dto.getNombreUsuario());
        assertEquals("Michi Centro", dto.getNombreLocal());
    }

    @Test
    void buscarPorId_noExiste_lanzaExcepcion() {
        when(boletaRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> boletaService.buscarPorId(99));

        assertEquals("¡Boleta no encontrada!", ex.getMessage());
    }

    @Test
    void buscarPorUsuario_devuelveLasBoletasDeEseUsuario() {
        when(boletaRepository.findByUsuarioId(1)).thenReturn(List.of(boleta));

        List<BoletaDTO> resultado = boletaService.buscarPorUsuario(1);

        assertEquals(1, resultado.size());
        assertEquals("B-0001", resultado.get(0).getNumeroBoleta());
    }

    @Test
    void eliminar_existente_borraYConfirma() {
        when(boletaRepository.findById(1)).thenReturn(Optional.of(boleta));

        String resultado = boletaService.eliminar(1);

        assertTrue(resultado.contains("eliminada exitosamente"));
        verify(boletaRepository).delete(boleta);
    }

    @Test
    void eliminar_noExiste_devuelveMensajeYNoBorra() {
        when(boletaRepository.findById(99)).thenReturn(Optional.empty());

        String resultado = boletaService.eliminar(99);

        assertTrue(resultado.contains("no existe"));
        verify(boletaRepository, never()).delete(any(Boleta.class));
    }
}