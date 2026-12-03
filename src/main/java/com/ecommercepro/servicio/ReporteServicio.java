package com.ecommercepro.servicio;

import com.ecommercepro.dao.ClienteDAO;
import com.ecommercepro.dao.PedidoDAO;
import com.ecommercepro.dao.ProductoDAO;
import com.ecommercepro.dao.ReporteDAO;
import com.ecommercepro.dto.ProductoMasVendidoDTO;
import com.ecommercepro.dto.ResumenDashboardDTO;
import com.ecommercepro.entidad.Pedido;
import com.ecommercepro.entidad.Producto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Capa de Servicio para el Dashboard Gerencial y Reportes Estadísticos (CUS-10).
 */
@Service
@RequiredArgsConstructor
public class ReporteServicio {

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;
    private final ProductoDAO productoDAO;
    private final ReporteDAO reporteDAO;

    @Transactional(readOnly = true)
    public ResumenDashboardDTO obtenerResumenDashboard() {
        BigDecimal ingresos = pedidoDAO.calcularIngresosTotales();
        long totalPedidos = pedidoDAO.count();
        long totalClientes = clienteDAO.count();
        long totalProductos = productoDAO.count();
        List<Producto> alertasStock = productoDAO.findProductosConStockBajo();
        List<Pedido> pedidosRecientes = pedidoDAO.findAllConClienteYDetalles()
                .stream()
                .limit(8)
                .toList();

        return ResumenDashboardDTO.builder()
                .ingresosTotales(ingresos != null ? ingresos : BigDecimal.ZERO)
                .totalPedidos(totalPedidos)
                .totalClientes(totalClientes)
                .totalProductos(totalProductos)
                .productosStockBajo(alertasStock.size())
                .pedidosRecientes(pedidosRecientes)
                .alertasStock(alertasStock)
                .build();
    }

    @Transactional(readOnly = true)
    public List<ProductoMasVendidoDTO> obtenerProductosMasVendidos(int limite) {
        return reporteDAO.obtenerProductosMasVendidos(limite);
    }

    @Transactional(readOnly = true)
    public Map<String, BigDecimal> obtenerIngresosPorCategoria() {
        return reporteDAO.obtenerIngresosPorCategoria();
    }

    @Transactional(readOnly = true)
    public List<Pedido> obtenerPedidosEnRango(LocalDate inicio, LocalDate fin) {
        return pedidoDAO.findPorRangoFechas(inicio, fin);
    }

    @Transactional(readOnly = true)
    public BigDecimal obtenerIngresosEnRango(LocalDate inicio, LocalDate fin) {
        return reporteDAO.obtenerIngresosEnRango(inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<Producto> obtenerAlertasReabastecimiento() {
        return productoDAO.findProductosConStockBajo();
    }
}
