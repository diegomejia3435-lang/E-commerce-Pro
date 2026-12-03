package com.ecommercepro.controlador;

import com.ecommercepro.dto.ItemCarritoDTO;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * Inyecta atributos globales (como el contador de ítems en el carrito) en todas las vistas Thymeleaf.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    public static final String SESSION_CARRITO = "CARRITO";

    @ModelAttribute("cantidadCarrito")
    @SuppressWarnings("unchecked")
    public int cantidadCarrito(HttpSession session) {
        if (session == null) {
            return 0;
        }
        List<ItemCarritoDTO> carrito = (List<ItemCarritoDTO>) session.getAttribute(SESSION_CARRITO);
        if (carrito == null) {
            return 0;
        }
        return carrito.stream().mapToInt(ItemCarritoDTO::getCantidad).sum();
    }
}
