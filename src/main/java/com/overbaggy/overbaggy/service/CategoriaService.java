package com.overbaggy.overbaggy.service;

import com.overbaggy.overbaggy.dto.CategoriaConProductosRequest;
import com.overbaggy.overbaggy.dto.CategoriaConProductosResponse;
import com.overbaggy.overbaggy.dto.CategoriaRequest;
import com.overbaggy.overbaggy.dto.CategoriaResponse;
import com.overbaggy.overbaggy.dto.ProductoResponse;
import com.overbaggy.overbaggy.entity.Categoria;
import com.overbaggy.overbaggy.entity.Producto;
import com.overbaggy.overbaggy.exception.ConflictException;
import com.overbaggy.overbaggy.exception.ResourceNotFoundException;
import com.overbaggy.overbaggy.repository.CategoriaRepository;
import com.overbaggy.overbaggy.repository.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    private CategoriaResponse aResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion());
    }

    private CategoriaConProductosResponse aResponseConProductos(Categoria c) {
        List<ProductoResponse> productos = c.getProductos().stream().map(ProductoService::aResponse).toList();
        return new CategoriaConProductosResponse(c.getId(), c.getNombre(), c.getDescripcion(), productos);
    }

    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));
    }

    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream().map(this::aResponse).toList();
    }

    public CategoriaResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    public List<CategoriaConProductosResponse> listarConProductos() {
        return categoriaRepository.findAllConProductos().stream().map(this::aResponseConProductos).toList();
    }

    public CategoriaConProductosResponse obtenerConProductos(Long id) {
        return categoriaRepository.findByIdConProductos(id)
                .map(this::aResponseConProductos)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        if (categoriaRepository.existsByNombre(request.nombre())) {
            throw new ConflictException("Ya existe una categoría con el nombre: " + request.nombre());
        }
        return aResponse(categoriaRepository.save(new Categoria(request.nombre(), request.descripcion())));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        if (!categoria.getNombre().equalsIgnoreCase(request.nombre())
                && categoriaRepository.existsByNombre(request.nombre())) {
            throw new ConflictException("Ya existe una categoría con el nombre: " + request.nombre());
        }
        categoria.setNombre(request.nombre());
        categoria.setDescripcion(request.descripcion());
        return aResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaConProductosResponse crearConProductos(CategoriaConProductosRequest request) {
        if (categoriaRepository.existsByNombre(request.nombre())) {
            throw new ConflictException("Ya existe una categoría con el nombre: " + request.nombre());
        }
        Categoria categoria = new Categoria(request.nombre(), request.descripcion());
        request.productos().forEach(p -> {
            Producto producto = new Producto(p.nombre(), p.descripcion(), p.precio(), p.stock(), categoria);
            producto.setImagenUrl(p.imagenUrl());
            categoria.agregarProducto(producto);
        });
        return aResponseConProductos(categoriaRepository.save(categoria));
    }

    @Transactional
    public int moverProductos(Long origenId, Long destinoId) {
        if (origenId.equals(destinoId)) {
            throw new IllegalArgumentException("La categoría de origen y destino deben ser distintas");
        }
        buscar(origenId);
        Categoria destino = buscar(destinoId);
        return productoRepository.moverProductos(origenId, destino);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productoRepository.contarPorCategoria(id) > 0) {
            throw new ConflictException("No se puede eliminar una categoría que tiene productos");
        }
        categoriaRepository.delete(categoria);
    }
}
