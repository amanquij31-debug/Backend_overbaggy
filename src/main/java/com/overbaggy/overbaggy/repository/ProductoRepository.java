package com.overbaggy.overbaggy.repository;

import com.overbaggy.overbaggy.entity.Categoria;
import com.overbaggy.overbaggy.entity.Producto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p FROM Producto p JOIN FETCH p.categoria ORDER BY p.id")
    List<Producto> findAllConCategoria();

    @Query("SELECT p FROM Producto p JOIN FETCH p.categoria WHERE p.id = :id")
    Optional<Producto> findByIdConCategoria(@Param("id") Long id);

    @Query("SELECT p FROM Producto p JOIN FETCH p.categoria c WHERE c.id = :categoriaId ORDER BY p.id")
    List<Producto> findByCategoriaId(@Param("categoriaId") Long categoriaId);

    @Query("SELECT p FROM Producto p JOIN FETCH p.categoria c WHERE LOWER(c.nombre) = LOWER(:nombre) ORDER BY p.id")
    List<Producto> findByNombreCategoria(@Param("nombre") String nombre);

    @Query("SELECT p FROM Producto p JOIN FETCH p.categoria c "
            + "WHERE c.id = :categoriaId AND p.precio BETWEEN :min AND :max ORDER BY p.precio")
    List<Producto> buscarPorCategoriaYPrecio(@Param("categoriaId") Long categoriaId,
                                             @Param("min") BigDecimal min,
                                             @Param("max") BigDecimal max);

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.categoria.id = :categoriaId")
    long contarPorCategoria(@Param("categoriaId") Long categoriaId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Producto p SET p.categoria = :destino WHERE p.categoria.id = :origenId")
    int moverProductos(@Param("origenId") Long origenId, @Param("destino") Categoria destino);
}
