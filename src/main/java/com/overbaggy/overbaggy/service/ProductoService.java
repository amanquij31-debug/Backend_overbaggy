package com.overbaggy.overbaggy.service;

import com.overbaggy.overbaggy.dto.ProductoRequest;
import com.overbaggy.overbaggy.dto.ProductoResponse;
import com.overbaggy.overbaggy.dto.ProductoSinCategoriaRequest;
import com.overbaggy.overbaggy.entity.Categoria;
import com.overbaggy.overbaggy.entity.Producto;
import com.overbaggy.overbaggy.exception.ResourceNotFoundException;
import com.overbaggy.overbaggy.repository.CategoriaRepository;
import com.overbaggy.overbaggy.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public static ProductoResponse aResponse(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getStock(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre(),
                p.getImagenUrl());
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));
    }

    private Producto buscarProducto(Long id) {
        return productoRepository.findByIdConCategoria(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
    }

    public List<ProductoResponse> listar() {
        return productoRepository.findAllConCategoria().stream().map(ProductoService::aResponse).toList();
    }

    public ProductoResponse obtener(Long id) {
        return aResponse(buscarProducto(id));
    }

    public List<ProductoResponse> listarPorCategoria(Long categoriaId) {
        buscarCategoria(categoriaId);
        return productoRepository.findByCategoriaId(categoriaId).stream().map(ProductoService::aResponse).toList();
    }

    public List<ProductoResponse> listarPorNombreCategoria(String nombre) {
        return productoRepository.findByNombreCategoria(nombre).stream().map(ProductoService::aResponse).toList();
    }

    public List<ProductoResponse> buscar(Long categoriaId, BigDecimal min, BigDecimal max) {
        buscarCategoria(categoriaId);
        return productoRepository.buscarPorCategoriaYPrecio(categoriaId, min, max).stream()
                .map(ProductoService::aResponse).toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        Categoria categoria = buscarCategoria(request.categoriaId());
        Producto producto = new Producto(request.nombre(), request.descripcion(), request.precio(),
                request.stock(), categoria);
        producto.setImagenUrl(request.imagenUrl());
        return aResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse crearEnCategoria(Long categoriaId, ProductoSinCategoriaRequest request) {
        Categoria categoria = buscarCategoria(categoriaId);
        Producto producto = new Producto(request.nombre(), request.descripcion(), request.precio(),
                request.stock(), categoria);
        producto.setImagenUrl(request.imagenUrl());
        return aResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarProducto(id);
        Categoria categoria = buscarCategoria(request.categoriaId());
        producto.setNombre(request.nombre());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        producto.setStock(request.stock());
        producto.setImagenUrl(request.imagenUrl());
        producto.setCategoria(categoria);
        return aResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse cambiarCategoria(Long id, Long categoriaId) {
        Producto producto = buscarProducto(id);
        Categoria categoria = buscarCategoria(categoriaId);
        producto.setCategoria(categoria);
        return aResponse(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarProducto(id);
        productoRepository.delete(producto);
    }
}
