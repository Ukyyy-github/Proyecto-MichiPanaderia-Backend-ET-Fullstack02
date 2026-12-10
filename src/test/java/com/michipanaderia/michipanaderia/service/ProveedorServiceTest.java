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

import com.michipanaderia.michipanaderia.DTO.ProveedorDTO;
import com.michipanaderia.michipanaderia.model.Proveedor;
import com.michipanaderia.michipanaderia.repository.ProveedorRepository;

@ExtendWith(MockitoExtension.class)
class ProveedorServiceTest {

    @Mock
    private ProveedorRepository proveedorRepository;

    @InjectMocks
    private ProveedorService proveedorService;

    private Proveedor proveedor;

    @BeforeEach
    void setUp() {
        proveedor = new Proveedor();
        proveedor.setId(1);
        proveedor.setNombreEmpresa("Harinas del Sur");
        proveedor.setInsumoPrincipal("Harina");
    }

    @Test
    void obtenerTodos_devuelveListaDeDTO() {
        when(proveedorRepository.findAll()).thenReturn(List.of(proveedor));

        List<ProveedorDTO> resultado = proveedorService.obtenerTodos();

        assertEquals(1, resultado.size());
        assertEquals("Harinas del Sur", resultado.get(0).getNombreEmpresa());
    }

    @Test
    void buscarPorId_noExiste_lanzaExcepcion() {
        when(proveedorRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> proveedorService.buscarPorId(99));

        assertEquals("¡Proveedor no encontrado!", ex.getMessage());
    }

    @Test
    void guardarProveedor_guarda() {
        when(proveedorRepository.save(proveedor)).thenReturn(proveedor);

        Proveedor guardado = proveedorService.guardarProveedor(proveedor);

        assertEquals("Harinas del Sur", guardado.getNombreEmpresa());
        verify(proveedorRepository).save(proveedor);
    }

    @Test
    void actualizarProveedores_cambiaSoloLoEnviado() {
        Proveedor cambios = new Proveedor();
        cambios.setEmail("contacto@harinasdelsur.cl");
        when(proveedorRepository.findById(1)).thenReturn(Optional.of(proveedor));
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(inv -> inv.getArgument(0));

        Proveedor actualizado = proveedorService.actualizarProveedores(1, cambios);

        assertEquals("contacto@harinasdelsur.cl", actualizado.getEmail());
        assertEquals("Harinas del Sur", actualizado.getNombreEmpresa());
    }

    @Test
    void eliminar_existente_borraYConfirma() {
        when(proveedorRepository.findById(1)).thenReturn(Optional.of(proveedor));

        String resultado = proveedorService.eliminar(1);

        assertTrue(resultado.contains("eliminado exitosamente"));
        verify(proveedorRepository).delete(proveedor);
    }

    @Test
    void eliminar_noExiste_devuelveMensajeYNoBorra() {
        when(proveedorRepository.findById(99)).thenReturn(Optional.empty());

        String resultado = proveedorService.eliminar(99);

        assertTrue(resultado.contains("no existe"));
        verify(proveedorRepository, never()).delete(any(Proveedor.class));
    }
}