package com.ecommercepro.servicio;

import com.ecommercepro.dao.DetallePedidoDAO;
import com.ecommercepro.dao.ProductoDAO;
import com.ecommercepro.entidad.Producto;
import com.ecommercepro.excepcion.NegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Capa de Servicio para la gestión del catálogo de productos y control de inventario (CUS-07).
 */
@Service
@RequiredArgsConstructor
public class ProductoServicio {

    private final ProductoDAO productoDAO;
    private final DetallePedidoDAO detallePedidoDAO;

    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return productoDAO.findAll();
    }

    @Transactional(readOnly = true)
    public List<Producto> buscarCatalogo(String q, String categoria) {
        String filtroTexto = (q != null && !q.isBlank()) ? q.trim() : null;
        String filtroCat = (categoria != null && !categoria.isBlank()) ? categoria.trim() : null;
        return productoDAO.buscarCatalogo(filtroTexto, filtroCat);
    }

    @Transactional(readOnly = true)
    public List<String> listarCategorias() {
        return productoDAO.listarCategorias();
    }

    @Transactional(readOnly = true)
    public Producto buscarPorId(Long id) {
        return productoDAO.findById(id)
                .orElseThrow(() -> new NegocioException("Producto no encontrado: " + id));
    }

    @Transactional(rollbackFor = Exception.class)
    public Producto guardar(Producto producto) {
        if (producto.getImagenUrl() != null && !producto.getImagenUrl().isBlank()) {
            String url = producto.getImagenUrl().trim();
            if (!url.startsWith("http://") && !url.startsWith("https://")
                    && !url.startsWith("data:image/") && !url.startsWith("/")) {
                throw new NegocioException("La URL de imagen debe comenzar con http://, https:// o data:image/");
            }
            producto.setImagenUrl(url);
        }
        if (producto.getStockMinimo() == null) {
            producto.setStockMinimo(5);
        }
        return productoDAO.save(producto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long idProducto) {
        Producto producto = buscarPorId(idProducto);
        if (detallePedidoDAO.existsByProducto_IdProducto(idProducto)) {
            throw new NegocioException(
                    "No se puede eliminar '" + producto.getNombre() + "' porque tiene pedidos asociados en el historial.");
        }
        productoDAO.delete(producto);
    }

    @Transactional(readOnly = true)
    public List<Producto> listarProductosConStockBajo() {
        return productoDAO.findProductosConStockBajo();
    }
}
