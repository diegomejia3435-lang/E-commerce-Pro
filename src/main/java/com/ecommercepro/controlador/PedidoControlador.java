package com.ecommercepro.controlador;

import com.ecommercepro.dto.ItemCarritoDTO;
import com.ecommercepro.entidad.Pedido;
import com.ecommercepro.excepcion.NegocioException;
import com.ecommercepro.servicio.PedidoServicio;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador MVC para la confirmación transaccional de pedidos (CUS-06)
 * y consulta de historial personal (CUS-05).
 */
@Controller
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoControlador {

    private final PedidoServicio pedidoServicio;

    @PostMapping("/confirmar")
    @SuppressWarnings("unchecked")
    public String confirmarPedido(HttpSession session,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        List<ItemCarritoDTO> carrito = (List<ItemCarritoDTO>) session.getAttribute(GlobalModelAdvice.SESSION_CARRITO);
        try {
            Pedido pedidoConfirmado = pedidoServicio.crearPedidoParaUsuario(authentication.getName(), carrito);
            if (carrito != null) {
                carrito.clear();
            }
            redirectAttributes.addFlashAttribute("exito",
                    "¡Pedido #" + pedidoConfirmado.getIdPedido() + " confirmado exitosamente! " +
                    "Total: S/ " + pedidoConfirmado.getTotal() + ". El inventario ha sido actualizado en tiempo real.");
            return "redirect:/pedidos/mis-pedidos";
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/carrito";
        }
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(Authentication authentication, Model model) {
        model.addAttribute("pedidos", pedidoServicio.listarPedidosDeUsuario(authentication.getName()));
        return "mis-pedidos";
    }
}
