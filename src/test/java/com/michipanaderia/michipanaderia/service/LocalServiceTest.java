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

import com.michipanaderia.michipanaderia.DTO.LocalDTO;
import com.michipanaderia.michipanaderia.model.Local;
import com.michipanaderia.michipanaderia.repository.LocalRepository;

@ExtendWith(MockitoExtension.class)
class LocalServiceTest {

    @Mock
    private LocalRepository localRepository;

    @InjectMocks
    private LocalService localService;

    private Local local;

    @BeforeEach
    void setUp() {
        local = new Local();
        local.setId(1);
        local.setNombre("Michi Centro");
        local.setDireccion("Av. Principal 123");
        local.setComunaCiudad("Santiago");
    }

    @Test
    void obtenerTodos_devuelveListaDeDTO() {
        when(localRepository.findAll()).thenReturn(List.of(local));

        List<LocalDTO> resultado = localService.obtenerTodos();

        assertEquals(1, resultado.size());
        assertEquals("Michi Centro", resultado.get(0).getNombre());
    }

    @Test
    void buscarPorId_existente_devuelveDTO() {
        when(localRepository.findById(1)).thenReturn(Optional.of(local));

        LocalDTO dto = localService.buscarPorId(1);

        assertEquals("Santiago", dto.getComunaCiudad());
    }

    @Test
    void buscarPorId_noExiste_lanzaExcepcion() {
        when(localRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> localService.buscarPorId(99));

        assertEquals("¡Local no encontrado!", ex.getMessage());
    }

    @Test
    void guardarLocal_guarda() {
        when(localRepository.save(local)).thenReturn(local);

        Local guardado = localService.guardarLocal(local);

        assertEquals("Michi Centro", guardado.getNombre());
        verify(localRepository).save(local);
    }

    @Test
    void actualizarLocales_cambiaSoloLoEnviado() {
        Local cambios = new Local();
        cambios.setTelefono("+56911112222");
        when(localRepository.findById(1)).thenReturn(Optional.of(local));
        when(localRepository.save(any(Local.class))).thenAnswer(inv -> inv.getArgument(0));

        Local actualizado = localService.actualizarLocales(1, cambios);

        assertEquals("+56911112222", actualizado.getTelefono());
        assertEquals("Michi Centro", actualizado.getNombre());
    }

    @Test
    void eliminar_existente_borraYConfirma() {
        when(localRepository.findById(1)).thenReturn(Optional.of(local));

        String resultado = localService.eliminar(1);

        assertTrue(resultado.contains("eliminado exitosamente"));
        verify(localRepository).delete(local);
    }

    @Test
    void eliminar_noExiste_devuelveMensajeYNoBorra() {
        when(localRepository.findById(99)).thenReturn(Optional.empty());

        String resultado = localService.eliminar(99);

        assertTrue(resultado.contains("no existe"));
        verify(localRepository, never()).delete(any(Local.class));
    }
}