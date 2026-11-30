package com.overbaggy.overbaggy.dto;

import java.util.List;

public record CategoriaConProductosResponse(
        Long id,
        String nombre,
        String descripcion,
        List<ProductoResponse> productos) {
}
