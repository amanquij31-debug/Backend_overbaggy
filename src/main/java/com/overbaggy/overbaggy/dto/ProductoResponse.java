package com.overbaggy.overbaggy.dto;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        int stock,
        Long categoriaId,
        String categoriaNombre,
        String imagenUrl) {
}
