package com.ecommercepro.controlador;

import com.ecommercepro.dto.ItemCarritoDTO;
import com.ecommercepro.entidad.Producto;
import com.ecommercepro.excepcion.NegocioException;
import com.ecommercepro.servicio.ProductoServicio;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controlador MVC para el carrito de compras del cliente autenticado.
 */
@Controller
@RequestMapping("/carrito")
@RequiredArgsConstructor
public class CarritoControlador {

    private final ProductoServicio productoServicio;

    @SuppressWarnings("unchecked")
    private List<ItemCarritoDTO> obtenerCarrito(HttpSession session) {
        List<ItemCarritoDTO> carrito = (List<ItemCarritoDTO>) session.getAttribute(GlobalModelAdvice.SESSION_CARRITO);
        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute(GlobalModelAdvice.SESSION_CARRITO, carrito);
        }
        return carrito;
    }

    @GetMapping
    public String verCarrito(HttpSession session, Model model) {
        List<ItemCarritoDTO> carrito = obtenerCarrito(session);
        // Sincronizar stock y precio actual desde MySQL en tiempo real
        for (ItemCarritoDTO item : carrito) {
            try {
                Producto p = productoServicio.buscarPorId(item.getIdProducto());
                item.setPrecioUnitario(p.getPrecio());
                item.setStockDisponible(p.getStock());
            } catch (NegocioException ignored) {
                item.setStockDisponible(0);
            }
        }
        BigDecimal total = carrito.stream()
                .map(ItemCarritoDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("items", carrito);
        model.addAttribute("total", total);
        return "carrito";
    }

    @PostMapping("/agregar")
    public String agregarAlCarrito(@RequestParam("idProducto") Long idProducto,
                                   @RequestParam(value = "cantidad", defaultValue = "1") Integer cantidad,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        try {
            if (cantidad == null || cantidad <= 0) {
                throw new NegocioException("La cantidad debe ser mayor a 0.");
            }
            Producto producto = productoServicio.buscarPorId(idProducto);
            if (producto.getStock() <= 0) {
                throw new NegocioException("El producto '" + producto.getNombre() + "' se encuentra agotado.");
            }

            List<ItemCarritoDTO> carrito = obtenerCarrito(session);
            Optional<ItemCarritoDTO> existente = carrito.stream()
                    .filter(i -> i.getIdProducto().equals(idProducto))
                    .findFirst();

            int nuevaCantidad = existente.map(i -> i.getCantidad() + cantidad).orElse(cantidad);
            if (nuevaCantidad > producto.getStock()) {
                throw new NegocioException(String.format(
                        "Stock insuficiente para %s. Disponible: %d, Solicitado: %d",
                        producto.getNombre(), producto.getStock(), nuevaCantidad));
            }

            if (existente.isPresent()) {
                existente.get().setCantidad(nuevaCantidad);
                existente.get().setStockDisponible(producto.getStock());
            } else {
                carrito.add(ItemCarritoDTO.builder()
                        .idProducto(producto.getIdProducto())
                        .nombre(producto.getNombre())
                        .categoria(producto.getCategoria())
                        .imagenUrl(producto.getImagenUrl())
                        .precioUnitario(producto.getPrecio())
                        .cantidad(cantidad)
                        .stockDisponible(producto.getStock())
                        .build());
            }

            redirectAttributes.addFlashAttribute("exito",
                    "Se agregó '" + producto.getNombre() + "' al carrito.");
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/catalogo";
    }

    @PostMapping("/actualizar")
    public String actualizarCantidad(@RequestParam("idProducto") Long idProducto,
                                     @RequestParam("cantidad") Integer cantidad,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        List<ItemCarritoDTO> carrito = obtenerCarrito(session);
        if (cantidad == null || cantidad <= 0) {
            carrito.removeIf(i -> i.getIdProducto().equals(idProducto));
            return "redirect:/carrito";
        }
        try {
            Producto producto = productoServicio.buscarPorId(idProducto);
            if (cantidad > producto.getStock()) {
                throw new NegocioException(String.format(
                        "Stock insuficiente para %s. Disponible: %d.",
                        producto.getNombre(), producto.getStock()));
            }
            carrito.stream()
                    .filter(i -> i.getIdProducto().equals(idProducto))
                    .findFirst()
                    .ifPresent(item -> {
                        item.setCantidad(cantidad);
                        item.setStockDisponible(producto.getStock());
                    });
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/carrito";
    }

    @PostMapping("/eliminar")
    public String eliminarDelCarrito(@RequestParam("idProducto") Long idProducto,
                                     HttpSession session) {
        obtenerCarrito(session).removeIf(i -> i.getIdProducto().equals(idProducto));
        return "redirect:/carrito";
    }

    @PostMapping("/vaciar")
    public String vaciarCarrito(HttpSession session) {
        obtenerCarrito(session).clear();
        return "redirect:/carrito";
    }
}
