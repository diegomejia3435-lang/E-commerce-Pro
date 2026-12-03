package com.ecommercepro.controlador;

import com.ecommercepro.servicio.ProductoServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador MVC del catálogo público de productos.
 */
@Controller
@RequiredArgsConstructor
public class ProductoControlador {

    private final ProductoServicio productoServicio;

    @GetMapping({"/", "/catalogo"})
    public String verCatalogo(@RequestParam(value = "q", required = false) String q,
                              @RequestParam(value = "categoria", required = false, defaultValue = "Todos") String categoria,
                              Model model) {
        model.addAttribute("productos", productoServicio.buscarCatalogo(q, categoria));
        model.addAttribute("categorias", productoServicio.listarCategorias());
        model.addAttribute("q", q != null ? q : "");
        model.addAttribute("categoriaSeleccionada", categoria);
        return "catalogo";
    }
}
