package com.michipanaderia.michipanaderia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import com.michipanaderia.michipanaderia.DTO.RedDTO;
import com.michipanaderia.michipanaderia.model.Red;
import com.michipanaderia.michipanaderia.repository.RedRepository;

@ExtendWith(MockitoExtension.class)
class RedServiceTest {

    @Mock
    private RedRepository redRepository;

    @InjectMocks
    private RedService redService;

    private Red red;

    @BeforeEach
    void setUp() {
        red = new Red();
        red.setId(1);
        red.setPlataforma("Instagram");
        red.setUrl("https://instagram.com/michipanaderia");
    }

    @Test
    void obtenerTodos_devuelveListaDeDTO() {
        when(redRepository.findAll()).thenReturn(List.of(red));

        List<RedDTO> resultado = redService.obtenerTodos();

        assertEquals(1, resultado.size());
        assertEquals("Instagram", resultado.get(0).getPlataforma());
    }

    @Test
    void buscarPorId_noExiste_lanzaExcepcion() {
        when(redRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> redService.buscarPorId(99));

        assertEquals("¡Red no encontrada!", ex.getMessage());
    }

    @Test
    void guardarRed_guarda() {
        when(redRepository.save(red)).thenReturn(red);

        Red guardada = redService.guardarRed(red);

        assertEquals("Instagram", guardada.getPlataforma());
        verify(redRepository).save(red);
    }

    @Test
    void actualizarRedes_cambiaSoloLoEnviado() {
        Red cambios = new Red();
        cambios.setUsuarioHandle("@michipanaderia");
        when(redRepository.findById(1)).thenReturn(Optional.of(red));
        when(redRepository.save(any(Red.class))).thenAnswer(inv -> inv.getArgument(0));

        Red actualizada = redService.actualizarRedes(1, cambios);

        assertEquals("@michipanaderia", actualizada.getUsuarioHandle());
        assertEquals("Instagram", actualizada.getPlataforma());
    }

    @Test
    void eliminar_existente_borraYConfirma() {
        when(redRepository.findById(1)).thenReturn(Optional.of(red));

        String resultado = redService.eliminar(1);

        assertTrue(resultado.contains("eliminada exitosamente"));
        verify(redRepository).delete(red);
    }

    @Test
    void eliminar_noExiste_devuelveMensajeYNoBorra() {
        when(redRepository.findById(99)).thenReturn(Optional.empty());

        String resultado = redService.eliminar(99);

        assertTrue(resultado.contains("no existe"));
        verify(redRepository, never()).delete(any(Red.class));
    }
}