package com.ecommercepro.dao.impl;

import com.ecommercepro.dao.ReporteDAO;
import com.ecommercepro.dto.ProductoMasVendidoDTO;
import com.ecommercepro.entidad.EstadoPedido;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación explícita del patrón DAO usando EntityManager de JPA/Hibernate
 * para ejecutar consultas agregadas JPQL sobre MySQL.
 */
@Repository
public class ReporteDAOImpl implements ReporteDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<ProductoMasVendidoDTO> obtenerProductosMasVendidos(int limite) {
        String jpql = """
                SELECT new com.ecommercepro.dto.ProductoMasVendidoDTO(
                    d.producto.idProducto,
                    d.producto.nombre,
                    d.producto.categoria,
                    SUM(d.cantidad),
                    SUM(d.subtotal)
                )
                FROM DetallePedido d
                WHERE d.pedido.estado <> :cancelado
                GROUP BY d.producto.idProducto, d.producto.nombre, d.producto.categoria
                ORDER BY SUM(d.cantidad) DESC
                """;
        return entityManager.createQuery(jpql, ProductoMasVendidoDTO.class)
                .setParameter("cancelado", EstadoPedido.CANCELADO)
                .setMaxResults(limite)
                .getResultList();
    }

    @Override
    public Map<String, BigDecimal> obtenerIngresosPorCategoria() {
        String jpql = """
                SELECT d.producto.categoria, SUM(d.subtotal)
                FROM DetallePedido d
                WHERE d.pedido.estado <> :cancelado
                GROUP BY d.producto.categoria
                ORDER BY SUM(d.subtotal) DESC
                """;
        List<Object[]> filas = entityManager.createQuery(jpql, Object[].class)
                .setParameter("cancelado", EstadoPedido.CANCELADO)
                .getResultList();

        Map<String, BigDecimal> resultado = new LinkedHashMap<>();
        for (Object[] fila : filas) {
            resultado.put((String) fila[0], (BigDecimal) fila[1]);
        }
        return resultado;
    }

    @Override
    public BigDecimal obtenerIngresosEnRango(LocalDate inicio, LocalDate fin) {
        String jpql = """
                SELECT COALESCE(SUM(p.total), 0)
                FROM Pedido p
                WHERE p.estado <> :cancelado
                  AND p.fechaPedido BETWEEN :inicio AND :fin
                """;
        return entityManager.createQuery(jpql, BigDecimal.class)
                .setParameter("cancelado", EstadoPedido.CANCELADO)
                .setParameter("inicio", inicio)
                .setParameter("fin", fin)
                .getSingleResult();
    }
}
