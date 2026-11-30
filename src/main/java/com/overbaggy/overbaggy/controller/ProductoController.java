package com.overbaggy.overbaggy.controller;

import com.overbaggy.overbaggy.dto.ProductoRequest;
import com.overbaggy.overbaggy.dto.ProductoResponse;
import com.overbaggy.overbaggy.service.ProductoService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoResponse> listar() {
        return productoService.listar();
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    @GetMapping("/categoria/{categoriaId}")
    public List<ProductoResponse> listarPorCategoria(@PathVariable Long categoriaId) {
        return productoService.listarPorCategoria(categoriaId);
    }

    @GetMapping("/categoria/nombre/{nombre}")
    public List<ProductoResponse> listarPorNombreCategoria(@PathVariable String nombre) {
        return productoService.listarPorNombreCategoria(nombre);
    }

    @GetMapping("/buscar")
    public List<ProductoResponse> buscar(
            @RequestParam Long categoriaId,
            @RequestParam(defaultValue = "0") BigDecimal precioMin,
            @RequestParam(defaultValue = "99999999.99") BigDecimal precioMax) {
        return productoService.buscar(categoriaId, precioMin, precioMax);
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @PutMapping("/{id}/categoria/{categoriaId}")
    public ProductoResponse cambiarCategoria(@PathVariable Long id, @PathVariable Long categoriaId) {
        return productoService.cambiarCategoria(id, categoriaId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
