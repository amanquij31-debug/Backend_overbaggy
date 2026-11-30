package com.overbaggy.overbaggy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.overbaggy.overbaggy.dto.ProductoRequest;
import com.overbaggy.overbaggy.dto.ProductoResponse;
import com.overbaggy.overbaggy.entity.Categoria;
import com.overbaggy.overbaggy.entity.Producto;
import com.overbaggy.overbaggy.exception.ResourceNotFoundException;
import com.overbaggy.overbaggy.repository.CategoriaRepository;
import com.overbaggy.overbaggy.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService productoService;

    private Categoria camisas;
    private Categoria pantalones;
    private Producto polo;

    @BeforeEach
    void setUp() {
        camisas = new Categoria("Camisas", "Camisas y polos");
        camisas.setId(1L);
        pantalones = new Categoria("Pantalones", "Jeans y pantalones");
        pantalones.setId(2L);
        polo = new Producto("Polo básico", "Algodón", new BigDecimal("49.90"), 20, camisas);
        polo.setId(10L);
    }

    @Test
    void crear_debeAsignarLaCategoriaExistente() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(camisas));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            p.setId(11L);
            return p;
        });

        ProductoResponse respuesta = productoService.crear(
                new ProductoRequest("Camisa", "Manga larga", new BigDecimal("89.90"), 35, 1L, null));

        assertEquals(11L, respuesta.id());
        assertEquals(1L, respuesta.categoriaId());
        assertEquals("Camisas", respuesta.categoriaNombre());
    }

    @Test
    void crear_conCategoriaInexistente_debeLanzarExcepcionYNoGuardar() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoService.crear(
                new ProductoRequest("Camisa", "Manga larga", new BigDecimal("89.90"), 35, 99L, null)));

        verify(productoRepository, never()).save(any());
    }

    @Test
    void cambiarCategoria_debeActualizarLaRelacion() {
        when(productoRepository.findByIdConCategoria(10L)).thenReturn(Optional.of(polo));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(pantalones));
        when(productoRepository.save(polo)).thenReturn(polo);

        ProductoResponse respuesta = productoService.cambiarCategoria(10L, 2L);

        assertEquals(2L, respuesta.categoriaId());
        assertEquals("Pantalones", respuesta.categoriaNombre());
    }

    @Test
    void obtener_cuandoNoExiste_debeLanzarExcepcion() {
        when(productoRepository.findByIdConCategoria(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoService.obtener(99L));
    }

    @Test
    void eliminar_debeBorrarElProductoExistente() {
        when(productoRepository.findByIdConCategoria(10L)).thenReturn(Optional.of(polo));

        productoService.eliminar(10L);

        verify(productoRepository).delete(polo);
    }
}
