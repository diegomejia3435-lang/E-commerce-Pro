package com.ecommercepro.controlador;

import com.ecommercepro.servicio.ReporteServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/**
 * Controlador MVC para el módulo de Reportes Gerenciales (CUS-10).
 */
@Controller
@RequestMapping("/admin/reportes")
@RequiredArgsConstructor
public class ReporteControlador {

    private final ReporteServicio reporteServicio;

    @GetMapping
    public String verReportes(
            @RequestParam(value = "inicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(value = "fin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            Model model) {

        LocalDate fechaFin = (fin != null) ? fin : LocalDate.now();
        LocalDate fechaInicio = (inicio != null) ? inicio : fechaFin.minusDays(30);

        model.addAttribute("inicio", fechaInicio);
        model.addAttribute("fin", fechaFin);
        model.addAttribute("resumen", reporteServicio.obtenerResumenDashboard());
        model.addAttribute("ingresosRango", reporteServicio.obtenerIngresosEnRango(fechaInicio, fechaFin));
        model.addAttribute("pedidosRango", reporteServicio.obtenerPedidosEnRango(fechaInicio, fechaFin));
        model.addAttribute("topProductos", reporteServicio.obtenerProductosMasVendidos(10));
        model.addAttribute("ingresosPorCategoria", reporteServicio.obtenerIngresosPorCategoria());
        model.addAttribute("alertasStock", reporteServicio.obtenerAlertasReabastecimiento());
        model.addAttribute("tabActiva", "reportes");
        return "admin-reportes";
    }
}
