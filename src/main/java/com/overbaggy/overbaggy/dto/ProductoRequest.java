package com.overbaggy.overbaggy.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank String nombre,
        String descripcion,
        @NotNull @DecimalMin("0.01") BigDecimal precio,
        @NotNull @PositiveOrZero Integer stock,
        @NotNull Long categoriaId,
        @Size(max = 500) @Pattern(regexp = "^(https?://\\S+|/img/\\S+)$", message = "debe empezar con http://, https:// o /img/") String imagenUrl) {
}
