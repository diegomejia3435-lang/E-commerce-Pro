package com.ecommercepro.controlador;

import com.ecommercepro.entidad.EstadoPedido;
import com.ecommercepro.entidad.Producto;
import com.ecommercepro.excepcion.NegocioException;
import com.ecommercepro.servicio.ClienteServicio;
import com.ecommercepro.servicio.PedidoServicio;
import com.ecommercepro.servicio.ProductoServicio;
import com.ecommercepro.servicio.ReporteServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC del Panel de Administración (CUS-07, CUS-08, CUS-09).
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminControlador {

    private final ReporteServicio reporteServicio;
    private final ProductoServicio productoServicio;
    private final PedidoServicio pedidoServicio;
    private final ClienteServicio clienteServicio;

    @GetMapping({"", "/", "/panel"})
    public String verPanel(Model model) {
        model.addAttribute("resumen", reporteServicio.obtenerResumenDashboard());
        model.addAttribute("tabActiva", "resumen");
        return "admin-panel";
    }

    // --- CUS-07: Gestión de Productos (CRUD Completo) ---

    @GetMapping("/productos")
    public String listarProductos(Model model) {
        if (!model.containsAttribute("productoForm")) {
            model.addAttribute("productoForm", new Producto());
        }
        model.addAttribute("productos", productoServicio.listarTodos());
        model.addAttribute("tabActiva", "productos");
        return "admin-productos";
    }

    @GetMapping("/productos/editar/{id}")
    public String editarProducto(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("productoForm", productoServicio.buscarPorId(id));
            model.addAttribute("productos", productoServicio.listarTodos());
            model.addAttribute("tabActiva", "productos");
            return "admin-productos";
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/productos";
        }
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@Valid @ModelAttribute("productoForm") Producto producto,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("productos", productoServicio.listarTodos());
            model.addAttribute("tabActiva", "productos");
            return "admin-productos";
        }
        try {
            boolean esEdicion = producto.getIdProducto() != null;
            productoServicio.guardar(producto);
            redirectAttributes.addFlashAttribute("exito",
                    esEdicion ? "Producto actualizado correctamente." : "Producto registrado correctamente.");
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/productos";
    }

    @PostMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            productoServicio.eliminar(id);
            redirectAttributes.addFlashAttribute("exito", "Producto eliminado del catálogo.");
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/productos";
    }

    // --- CUS-09: Gestión de Pedidos ---

    @GetMapping("/pedidos")
    public String listarPedidos(Model model) {
        model.addAttribute("pedidos", pedidoServicio.listarTodosLosPedidos());
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("tabActiva", "pedidos");
        return "admin-pedidos";
    }

    @GetMapping("/pedidos/{id}")
    public String verDetallePedido(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("pedido", pedidoServicio.buscarPorIdConDetalles(id));
            model.addAttribute("estados", EstadoPedido.values());
            model.addAttribute("tabActiva", "pedidos");
            return "admin-pedido-detalle";
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/pedidos";
        }
    }

    @PostMapping("/pedidos/{id}/estado")
    public String cambiarEstadoPedido(@PathVariable("id") Long id,
                                      @RequestParam("estado") EstadoPedido estado,
                                      RedirectAttributes redirectAttributes) {
        try {
            pedidoServicio.actualizarEstado(id, estado);
            String mensaje = estado == EstadoPedido.CANCELADO
                    ? "Pedido #" + id + " cancelado. El stock fue repuesto automáticamente al inventario."
                    : "Estado del pedido #" + id + " actualizado a " + estado + ".";
            redirectAttributes.addFlashAttribute("exito", mensaje);
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/pedidos";
    }

    // --- CUS-08: Gestión de Clientes ---

    @GetMapping("/clientes")
    public String listarClientes(Model model) {
        model.addAttribute("clientes", clienteServicio.listarTodosLosClientes());
        model.addAttribute("tabActiva", "clientes");
        return "admin-clientes";
    }

    @GetMapping("/clientes/{id}")
    public String verInfoCliente(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("perfil", clienteServicio.obtenerPerfilPorClienteId(id));
            model.addAttribute("tabActiva", "clientes");
            return "admin-cliente-detalle";
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/clientes";
        }
    }

    @PostMapping("/clientes/eliminar/{id}")
    public String eliminarCliente(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            clienteServicio.eliminarCliente(id);
            redirectAttributes.addFlashAttribute("exito", "Cliente eliminado correctamente.");
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/clientes";
    }
}
