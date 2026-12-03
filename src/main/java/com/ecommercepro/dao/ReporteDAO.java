package com.ecommercepro.dao;

import com.ecommercepro.dto.ProductoMasVendidoDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Interfaz DAO explícita para consultas analíticas y reportes gerenciales (CUS-10),
 * implementada directamente sobre Hibernate EntityManager (JPQL).
 */
public interface ReporteDAO {

    List<ProductoMasVendidoDTO> obtenerProductosMasVendidos(int limite);

    Map<String, BigDecimal> obtenerIngresosPorCategoria();

    BigDecimal obtenerIngresosEnRango(LocalDate inicio, LocalDate fin);
}
