package com.ecommercepro.dao;

import com.ecommercepro.entidad.EstadoPedido;
import com.ecommercepro.entidad.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Patrón DAO para la entidad Pedido con consultas optimizadas (JOIN FETCH) en Hibernate.
 */
@Repository
public interface PedidoDAO extends JpaRepository<Pedido, Long> {

    @Query("SELECT DISTINCT p FROM Pedido p " +
           "LEFT JOIN FETCH p.cliente " +
           "LEFT JOIN FETCH p.detalles d " +
           "LEFT JOIN FETCH d.producto " +
           "WHERE p.cliente.idCliente = :idCliente " +
           "ORDER BY p.idPedido DESC")
    List<Pedido> findByClienteIdConDetalles(@Param("idCliente") Long idCliente);

    @Query("SELECT DISTINCT p FROM Pedido p " +
           "LEFT JOIN FETCH p.cliente " +
           "LEFT JOIN FETCH p.detalles d " +
           "LEFT JOIN FETCH d.producto " +
           "ORDER BY p.idPedido DESC")
    List<Pedido> findAllConClienteYDetalles();

    @Query("SELECT p FROM Pedido p " +
           "LEFT JOIN FETCH p.cliente " +
           "LEFT JOIN FETCH p.detalles d " +
           "LEFT JOIN FETCH d.producto " +
           "WHERE p.idPedido = :idPedido")
    Optional<Pedido> findByIdConDetalles(@Param("idPedido") Long idPedido);

    @Query("SELECT COALESCE(SUM(p.total), 0) FROM Pedido p WHERE p.estado <> com.ecommercepro.entidad.EstadoPedido.CANCELADO")
    BigDecimal calcularIngresosTotales();

    @Query("SELECT DISTINCT p FROM Pedido p " +
           "LEFT JOIN FETCH p.cliente " +
           "WHERE p.fechaPedido BETWEEN :inicio AND :fin " +
           "ORDER BY p.fechaPedido DESC, p.idPedido DESC")
    List<Pedido> findPorRangoFechas(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    long countByEstado(EstadoPedido estado);
}
