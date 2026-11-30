package com.overbaggy.overbaggy.repository;

import com.overbaggy.overbaggy.entity.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNombre(String nombre);

    @Query("SELECT DISTINCT c FROM Categoria c LEFT JOIN FETCH c.productos ORDER BY c.nombre")
    List<Categoria> findAllConProductos();

    @Query("SELECT c FROM Categoria c LEFT JOIN FETCH c.productos WHERE c.id = :id")
    Optional<Categoria> findByIdConProductos(@Param("id") Long id);
}
