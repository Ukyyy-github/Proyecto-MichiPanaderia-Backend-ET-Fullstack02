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

import com.michipanaderia.michipanaderia.DTO.CategoriaDTO;
import com.michipanaderia.michipanaderia.model.Categoria;
import com.michipanaderia.michipanaderia.repository.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1);
        categoria.setNombre("Pasteles");
        categoria.setDescripcion("Pasteles y tortas");
    }

    @Test
    void obtenerTodos_devuelveListaDeDTO() {
        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));

        List<CategoriaDTO> resultado = categoriaService.obtenerTodos();

        assertEquals(1, resultado.size());
        assertEquals("Pasteles", resultado.get(0).getNombre());
    }

    @Test
    void buscarPorId_existente_devuelveDTO() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));

        CategoriaDTO dto = categoriaService.buscarPorId(1);

        assertEquals("Pasteles", dto.getNombre());
        assertEquals("Pasteles y tortas", dto.getDescripcion());
    }

    @Test
    void buscarPorId_noExiste_lanzaExcepcion() {
        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> categoriaService.buscarPorId(99));

        assertEquals("¡Categoría no encontrada!", ex.getMessage());
    }

    @Test
    void guardarCategoria_nombreRepetido_lanzaExcepcionYNoGuarda() {
        when(categoriaRepository.existsByNombre("Pasteles")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoriaService.guardarCategoria(categoria));

        assertEquals("¡Ya existe una categoría con ese nombre!", ex.getMessage());
        verify(categoriaRepository, never()).save(any(Categoria.class));
    }

    @Test
    void guardarCategoria_nombreNuevo_guarda() {
        when(categoriaRepository.existsByNombre("Pasteles")).thenReturn(false);
        when(categoriaRepository.save(categoria)).thenReturn(categoria);

        Categoria guardada = categoriaService.guardarCategoria(categoria);

        assertEquals("Pasteles", guardada.getNombre());
        verify(categoriaRepository).save(categoria);
    }

    @Test
    void actualizarCategorias_nombreRepetido_lanzaExcepcionYNoGuarda() {
        Categoria cambios = new Categoria();
        cambios.setNombre("Panes");
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.existsByNombre("Panes")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoriaService.actualizarCategorias(1, cambios));

        assertEquals("¡Ya existe una categoría con ese nombre!", ex.getMessage());
        verify(categoriaRepository, never()).save(any(Categoria.class));
    }

    @Test
    void eliminar_existente_borraYConfirma() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));

        String resultado = categoriaService.eliminar(1);

        assertTrue(resultado.contains("eliminada exitosamente"));
        verify(categoriaRepository).delete(categoria);
    }

    @Test
    void eliminar_noExiste_devuelveMensajeYNoBorra() {
        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        String resultado = categoriaService.eliminar(99);

        assertTrue(resultado.contains("no existe"));
        verify(categoriaRepository, never()).delete(any(Categoria.class));
    }
}