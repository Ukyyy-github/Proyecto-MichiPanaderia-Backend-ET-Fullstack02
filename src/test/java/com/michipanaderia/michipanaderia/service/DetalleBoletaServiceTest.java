package com.michipanaderia.michipanaderia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.michipanaderia.michipanaderia.model.Boleta;
import com.michipanaderia.michipanaderia.model.DetalleBoleta;
import com.michipanaderia.michipanaderia.model.Producto;
import com.michipanaderia.michipanaderia.repository.BoletaRepository;
import com.michipanaderia.michipanaderia.repository.DetalleBoletaRepository;
import com.michipanaderia.michipanaderia.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class DetalleBoletaServiceTest {

    @Mock
    private DetalleBoletaRepository detalleBoletaRepository;

    @Mock
    private BoletaRepository boletaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private DetalleBoletaService detalleBoletaService;

    private Producto producto;
    private Boleta boleta;
    private DetalleBoleta detalle;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setId(1);
        producto.setNombre("Torta de chocolate");
        producto.setPrecio(new BigDecimal("15990"));
        producto.setStock(10);
        producto.setActivo(true);

        boleta = new Boleta();
        boleta.setId(1);

        detalle = new DetalleBoleta();
        detalle.setCantidad(2);
        detalle.setBoleta(boleta);
        detalle.setProducto(producto);
    }

    @Test
    void guardarDetalle_tomaPrecioDelProducto_calculaSubtotalYDescuentaStock() {
        when(boletaRepository.findById(1)).thenReturn(Optional.of(boleta));
        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));
        when(detalleBoletaRepository.save(any(DetalleBoleta.class))).thenAnswer(inv -> inv.getArgument(0));

        // El cliente envía solo ids y valores falsos de precio: el servicio debe ignorarlos y usar los de la base
        Boleta soloIdBoleta = new Boleta();
        soloIdBoleta.setId(1);
        Producto soloIdProducto = new Producto();
        soloIdProducto.setId(1);
        detalle.setBoleta(soloIdBoleta);
        detalle.setProducto(soloIdProducto);
        detalle.setPrecioUnitario(new BigDecimal("1"));
        detalle.setSubtotalLinea(new BigDecimal("1"));

        DetalleBoleta guardado = detalleBoletaService.guardarDetalle(detalle);

        assertSame(boleta, guardado.getBoleta());
        assertSame(producto, guardado.getProducto());
        assertEquals(0, new BigDecimal("15990").compareTo(guardado.getPrecioUnitario()));
        assertEquals(0, new BigDecimal("31980").compareTo(guardado.getSubtotalLinea()));
        assertEquals(8, producto.getStock());
        verify(productoRepository).save(producto);
    }

    @Test
    void guardarDetalle_stockInsuficiente_lanzaExcepcionYNoGuarda() {
        detalle.setCantidad(999);
        when(boletaRepository.findById(1)).thenReturn(Optional.of(boleta));
        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> detalleBoletaService.guardarDetalle(detalle));

        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        assertEquals(10, producto.getStock());
        verify(detalleBoletaRepository, never()).save(any(DetalleBoleta.class));
    }

    @Test
    void guardarDetalle_productoInactivo_lanzaExcepcion() {
        producto.setActivo(false);
        when(boletaRepository.findById(1)).thenReturn(Optional.of(boleta));
        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> detalleBoletaService.guardarDetalle(detalle));

        assertTrue(ex.getMessage().contains("no está disponible"));
        verify(detalleBoletaRepository, never()).save(any(DetalleBoleta.class));
    }

    @Test
    void eliminar_devuelveElStockAlProducto() {
        producto.setStock(8);
        detalle.setId(5);
        when(detalleBoletaRepository.findById(5)).thenReturn(Optional.of(detalle));

        String resultado = detalleBoletaService.eliminar(5);

        assertEquals(10, producto.getStock());
        assertTrue(resultado.contains("eliminado exitosamente"));
        verify(detalleBoletaRepository).delete(detalle);
    }
}