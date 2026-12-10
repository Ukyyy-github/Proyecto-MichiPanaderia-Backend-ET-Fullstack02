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

import com.michipanaderia.michipanaderia.DTO.RolDTO;
import com.michipanaderia.michipanaderia.model.Rol;
import com.michipanaderia.michipanaderia.repository.RolRepository;

@ExtendWith(MockitoExtension.class)
class RolServiceTest {

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private RolService rolService;

    private Rol rolAdmin;

    @BeforeEach
    void setUp() {
        rolAdmin = new Rol(1, "ROLE_ADMIN");
    }

    @Test
    void obtenerTodos_devuelveListaDeDTO() {
        when(rolRepository.findAll()).thenReturn(List.of(rolAdmin));

        List<RolDTO> resultado = rolService.obtenerTodos();

        assertEquals(1, resultado.size());
        assertEquals("ROLE_ADMIN", resultado.get(0).getNombre());
    }

    @Test
    void buscarPorId_existente_devuelveDTO() {
        when(rolRepository.findById(1)).thenReturn(Optional.of(rolAdmin));

        RolDTO resultado = rolService.buscarPorId(1);

        assertEquals(1, resultado.getId());
        assertEquals("ROLE_ADMIN", resultado.getNombre());
    }

    @Test
    void buscarPorId_noExiste_lanzaExcepcion() {
        when(rolRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> rolService.buscarPorId(99));

        assertEquals("¡Rol no encontrado!", ex.getMessage());
    }

    @Test
    void guardarRol_nombreRepetido_lanzaExcepcionYNoGuarda() {
        when(rolRepository.existsByNombre("ROLE_ADMIN")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> rolService.guardarRol(rolAdmin));

        assertEquals("¡Ya existe un rol con ese nombre!", ex.getMessage());
        verify(rolRepository, never()).save(any(Rol.class));
    }

    @Test
    void guardarRol_nombreNuevo_guarda() {
        when(rolRepository.existsByNombre("ROLE_ADMIN")).thenReturn(false);
        when(rolRepository.save(rolAdmin)).thenReturn(rolAdmin);

        Rol guardado = rolService.guardarRol(rolAdmin);

        assertEquals("ROLE_ADMIN", guardado.getNombre());
        verify(rolRepository).save(rolAdmin);
    }

    @Test
    void eliminar_noExiste_devuelveMensajeYNoBorra() {
        when(rolRepository.findById(99)).thenReturn(Optional.empty());

        String resultado = rolService.eliminar(99);

        assertTrue(resultado.contains("no existe"));
        verify(rolRepository, never()).delete(any(Rol.class));
    }

    @Test
    void eliminar_existente_borraYConfirma() {
        when(rolRepository.findById(1)).thenReturn(Optional.of(rolAdmin));

        String resultado = rolService.eliminar(1);

        assertTrue(resultado.contains("eliminado exitosamente"));
        verify(rolRepository).delete(rolAdmin);
    }
}