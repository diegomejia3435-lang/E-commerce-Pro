package com.ecommercepro.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DTO que representa un ítem en el carrito de compras de sesión del cliente.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemCarritoDTO implements Serializable {

    private Long idProducto;
    private String nombre;
    private String categoria;
    private String imagenUrl;
    private BigDecimal precioUnitario;
    private Integer cantidad;
    private Integer stockDisponible;

    public BigDecimal getSubtotal() {
        if (precioUnitario == null || cantidad == null) {
            return BigDecimal.ZERO;
        }
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
