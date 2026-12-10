package com.michipanaderia.michipanaderia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.michipanaderia.michipanaderia.DTO.ProductoDTO;
import com.michipanaderia.michipanaderia.model.Categoria;
import com.michipanaderia.michipanaderia.model.Producto;
import com.michipanaderia.michipanaderia.repository.CategoriaRepository;
import com.michipanaderia.michipanaderia.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService productoService;

    private Categoria categoria;
    private Producto producto;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1);
        categoria.setNombre("Pasteles");

        producto = new Producto();
        producto.setId(1);
        producto.setNombre("Torta de chocolate");
        producto.setPrecio(new BigDecimal("15990"));
        producto.setStock(10);
        producto.setActivo(true);
        producto.setCategoria(categoria);
    }

    @Test
    void obtenerTodos_devuelveDTOConNombreDeCategoria() {
        when(productoRepository.findAll()).thenReturn(List.of(producto));

        List<ProductoDTO> resultado = productoService.obtenerTodos();

        assertEquals(1, resultado.size());
        assertEquals("Torta de chocolate", resultado.get(0).getNombre());
        assertEquals("Pasteles", resultado.get(0).getNombreCategoria());
    }

    @Test
    void buscarPorId_existente_devuelveDTO() {
        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));

        ProductoDTO dto = productoService.buscarPorId(1);

        assertEquals(1, dto.getIdCategoria());
        assertEquals("Pasteles", dto.getNombreCategoria());
    }

    @Test
    void buscarPorId_noExiste_lanzaExcepcion() {
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> productoService.buscarPorId(99));

        assertEquals("¡Producto no encontrado!", ex.getMessage());
    }

    @Test
    void buscarPorCategoria_devuelveLosProductosDeEsaCategoria() {
        when(productoRepository.findByCategoriaId(1)).thenReturn(List.of(producto));

        List<ProductoDTO> resultado = productoService.buscarPorCategoria(1);

        assertEquals(1, resultado.size());
        assertEquals("Pasteles", resultado.get(0).getNombreCategoria());
    }

    @Test
    void guardarProducto_categoriaExistente_laCargaDesdeLaBase() {
        Producto nuevo = new Producto();
        nuevo.setNombre("Pan de masa madre");
        nuevo.setPrecio(new BigDecimal("3500"));
        Categoria soloId = new Categoria();
        soloId.setId(1);
        nuevo.setCategoria(soloId);

        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto guardado = productoService.guardarProducto(nuevo);

        assertEquals("Pasteles", guardado.getCategoria().getNombre());
        verify(productoRepository).save(nuevo);
    }

    @Test
    void guardarProducto_categoriaInexistente_lanzaExcepcionYNoGuarda() {
        Producto nuevo = new Producto();
        nuevo.setNombre("Pan de masa madre");
        Categoria soloId = new Categoria();
        soloId.setId(99);
        nuevo.setCategoria(soloId);

        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> productoService.guardarProducto(nuevo));

        assertEquals("¡La categoría indicada no existe!", ex.getMessage());
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void actualizarProductos_cambiaLosCamposEnviadosYDejaElResto() {
        Producto cambios = new Producto();
        cambios.setPrecio(new BigDecimal("17990"));
        cambios.setStock(8);

        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto actualizado = productoService.actualizarProductos(1, cambios);

        assertEquals(0, new BigDecimal("17990").compareTo(actualizado.getPrecio()));
        assertEquals(8, actualizado.getStock());
        assertEquals("Torta de chocolate", actualizado.getNombre());
    }

    @Test
    void actualizarProductos_noExiste_lanzaExcepcionYNoGuarda() {
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productoService.actualizarProductos(99, new Producto()));

        assertEquals("¡Producto no existe en los registros!", ex.getMessage());
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void eliminar_existente_borraYConfirma() {
        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));

        String resultado = productoService.eliminar(1);

        assertTrue(resultado.contains("eliminado exitosamente"));
        verify(productoRepository).delete(producto);
    }

    @Test
    void eliminar_noExiste_devuelveMensajeYNoBorra() {
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        String resultado = productoService.eliminar(99);

        assertTrue(resultado.contains("no existe"));
        verify(productoRepository, never()).delete(any(Producto.class));
    }
}