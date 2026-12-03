package com.ecommercepro.dao;

import com.ecommercepro.entidad.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Patrón DAO para la entidad DetallePedido.
 */
@Repository
public interface DetallePedidoDAO extends JpaRepository<DetallePedido, Long> {

    boolean existsByProducto_IdProducto(Long idProducto);
}
