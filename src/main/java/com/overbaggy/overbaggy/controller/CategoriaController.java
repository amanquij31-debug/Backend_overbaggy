package com.overbaggy.overbaggy.controller;

import com.overbaggy.overbaggy.dto.CategoriaConProductosRequest;
import com.overbaggy.overbaggy.dto.CategoriaConProductosResponse;
import com.overbaggy.overbaggy.dto.CategoriaRequest;
import com.overbaggy.overbaggy.dto.CategoriaResponse;
import com.overbaggy.overbaggy.dto.ProductoResponse;
import com.overbaggy.overbaggy.dto.ProductoSinCategoriaRequest;
import com.overbaggy.overbaggy.service.CategoriaService;
import com.overbaggy.overbaggy.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;

    public CategoriaController(CategoriaService categoriaService, ProductoService productoService) {
        this.categoriaService = categoriaService;
        this.productoService = productoService;
    }

    @GetMapping
    public List<CategoriaResponse> listar() {
        return categoriaService.listar();
    }

    @GetMapping("/{id}")
    public CategoriaResponse obtener(@PathVariable Long id) {
        return categoriaService.obtener(id);
    }

    @GetMapping("/{id}/productos")
    public List<ProductoResponse> listarProductos(@PathVariable Long id) {
        return productoService.listarPorCategoria(id);
    }

    @GetMapping("/con-productos")
    public List<CategoriaConProductosResponse> listarConProductos() {
        return categoriaService.listarConProductos();
    }

    @GetMapping("/{id}/detalle")
    public CategoriaConProductosResponse detalle(@PathVariable Long id) {
        return categoriaService.obtenerConProductos(id);
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(request));
    }

    @PostMapping("/con-productos")
    public ResponseEntity<CategoriaConProductosResponse> crearConProductos(
            @Valid @RequestBody CategoriaConProductosRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crearConProductos(request));
    }

    @PostMapping("/{id}/productos")
    public ResponseEntity<ProductoResponse> crearProducto(
            @PathVariable Long id, @Valid @RequestBody ProductoSinCategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crearEnCategoria(id, request));
    }

    @PutMapping("/{id}")
    public CategoriaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request) {
        return categoriaService.actualizar(id, request);
    }

    @PutMapping("/{origenId}/mover-productos/{destinoId}")
    public Map<String, Integer> moverProductos(@PathVariable Long origenId, @PathVariable Long destinoId) {
        return Map.of("productosMovidos", categoriaService.moverProductos(origenId, destinoId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
