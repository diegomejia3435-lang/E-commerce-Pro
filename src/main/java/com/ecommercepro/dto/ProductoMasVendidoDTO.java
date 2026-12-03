package com.ecommercepro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO utilizado en Reportes Gerenciales (CUS-10) para mostrar los productos más vendidos
 * y resumen por categoría.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoMasVendidoDTO {

    private Long idProducto;
    private String nombreProducto;
    private String categoria;
    private Long unidadesVendidas;
    private BigDecimal ingresosGenerados;
}
