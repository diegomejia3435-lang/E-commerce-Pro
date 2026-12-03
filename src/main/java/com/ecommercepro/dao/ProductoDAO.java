package com.ecommercepro.dao;

import com.ecommercepro.entidad.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Patrón DAO para la entidad Producto.
 * Incluye bloqueo pesimista (PESSIMISTIC_WRITE) para garantizar consistencia ACID
 * y erradicar sobreventas durante picos de demanda concurrentes (RNF-03).
 */
@Repository
public interface ProductoDAO extends JpaRepository<Producto, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.idProducto = :id")
    Optional<Producto> findByIdParaActualizar(@Param("id") Long id);

    List<Producto> findByStockGreaterThanOrderByIdProductoDesc(Integer stock);

    @Query("SELECT p FROM Producto p WHERE " +
           "(:q IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "AND (:categoria IS NULL OR :categoria = '' OR :categoria = 'Todos' OR p.categoria = :categoria) " +
           "ORDER BY p.idProducto DESC")
    List<Producto> buscarCatalogo(@Param("q") String q, @Param("categoria") String categoria);

    @Query("SELECT DISTINCT p.categoria FROM Producto p ORDER BY p.categoria ASC")
    List<String> listarCategorias();

    @Query("SELECT p FROM Producto p WHERE p.stock <= p.stockMinimo ORDER BY p.stock ASC")
    List<Producto> findProductosConStockBajo();
}
