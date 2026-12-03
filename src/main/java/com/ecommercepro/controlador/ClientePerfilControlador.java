package com.ecommercepro.controlador;

import com.ecommercepro.dto.ClientePerfilDTO;
import com.ecommercepro.dto.PreferenciasDTO;
import com.ecommercepro.excepcion.NegocioException;
import com.ecommercepro.servicio.ClienteServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC del portal "Mi Cuenta" (CUS-02, CUS-03 y CUS-04).
 */
@Controller
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClientePerfilControlador {

    private final ClienteServicio clienteServicio;

    @GetMapping("/mi-perfil")
    public String verMiCuenta(Authentication authentication, Model model) {
        ClientePerfilDTO perfil = clienteServicio.obtenerPerfilPorUsuario(authentication.getName());
        PreferenciasDTO prefs = PreferenciasDTO.builder()
                .idioma(perfil.getClienteInfo().getIdioma())
                .metodoPago(perfil.getClienteInfo().getMetodoPago())
                .notifEmail(perfil.getClienteInfo().isNotifEmail())
                .notifSms(perfil.getClienteInfo().isNotifSms())
                .notifPromociones(perfil.getClienteInfo().isNotifPromociones())
                .build();

        model.addAttribute("perfil", perfil);
        model.addAttribute("preferencias", prefs);
        return "perfil-cliente";
    }

    @PostMapping("/preferencias")
    public String actualizarPreferencias(@ModelAttribute("preferencias") PreferenciasDTO dto,
                                         Authentication authentication,
                                         RedirectAttributes redirectAttributes) {
        try {
            clienteServicio.actualizarPreferencias(authentication.getName(), dto);
            redirectAttributes.addFlashAttribute("exito", "Preferencias actualizadas correctamente.");
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/clientes/mi-perfil";
    }

    @PostMapping("/comentarios")
    public String agregarComentario(@RequestParam("texto") String texto,
                                    Authentication authentication,
                                    RedirectAttributes redirectAttributes) {
        try {
            clienteServicio.agregarComentario(authentication.getName(), texto);
            redirectAttributes.addFlashAttribute("exito", "Tu comentario fue publicado correctamente.");
        } catch (NegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/clientes/mi-perfil";
    }
}
