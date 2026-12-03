package com.ecommercepro.dto;

import com.ecommercepro.entidad.Pedido;
import com.ecommercepro.entidad.Producto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO para los indicadores KPI del Dashboard del Panel de Administración.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenDashboardDTO {

    private BigDecimal ingresosTotales;
    private long totalPedidos;
    private long totalClientes;
    private long totalProductos;
    private long productosStockBajo;
    private List<Pedido> pedidosRecientes;
    private List<Producto> alertasStock;
}
