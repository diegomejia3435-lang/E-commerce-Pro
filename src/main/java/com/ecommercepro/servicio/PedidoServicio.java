package com.ecommercepro.servicio;

import com.ecommercepro.dao.DetallePedidoDAO;
import com.ecommercepro.dao.PedidoDAO;
import com.ecommercepro.dao.ProductoDAO;
import com.ecommercepro.dao.UsuarioDAO;
import com.ecommercepro.dto.ItemCarritoDTO;
import com.ecommercepro.entidad.*;
import com.ecommercepro.excepcion.NegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Capa de Servicio transaccional para la gestión de pedidos (CUS-05, CUS-06, CUS-09).
 * Implementa el flujo To-Be del informe: validación de stock y descuento atómico (ACID)
 * dentro de una única transacción @Transactional con bloqueo pesimista para erradicar sobreventas.
 */
@Service
@RequiredArgsConstructor
public class PedidoServicio {

    private final PedidoDAO pedidoDAO;
    private final DetallePedidoDAO detallePedidoDAO;
    private final ProductoDAO productoDAO;
    private final UsuarioDAO usuarioDAO;

    /**
     * Realización de CUS-06 (Realizar Pedido):
     * Valida stock real en MySQL, descuenta unidades atómicamente y registra Pedido + DetallePedido.
     */
    @Transactional(rollbackFor = Exception.class)
    public Pedido crearPedidoParaUsuario(String nombreUsuario, List<ItemCarritoDTO> items) {
        if (items == null || items.isEmpty()) {
            throw new NegocioException("El carrito de compras está vacío.");
        }

        Usuario usuario = usuarioDAO.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado: " + nombreUsuario));

        Cliente cliente = usuario.getCliente();
        if (cliente == null) {
            throw new NegocioException("La cuenta actual no tiene un perfil de cliente asociado para comprar.");
        }

        Pedido pedido = Pedido.builder()
                .cliente(cliente)
                .fechaPedido(LocalDate.now())
                .estado(EstadoPedido.PENDIENTE)
                .total(BigDecimal.ZERO)
                .build();
        pedido = pedidoDAO.save(pedido);

        BigDecimal totalAcumulado = BigDecimal.ZERO;

        for (ItemCarritoDTO item : items) {
            if (item.getCantidad() == null || item.getCantidad() <= 0 || item.getCantidad() > 9999) {
                throw new NegocioException("Cantidad inválida (debe estar entre 1 y 9999).");
            }

            // Bloqueo pesimista sobre el producto para evitar condiciones de carrera (sobreventas)
            Producto producto = productoDAO.findByIdParaActualizar(item.getIdProducto())
                    .orElseThrow(() -> new NegocioException("Producto no encontrado: " + item.getIdProducto()));

            if (producto.getStock() < item.getCantidad()) {
                throw new NegocioException(String.format(
                        "Stock insuficiente para el producto %s. Disponible: %d, Solicitado: %d",
                        producto.getNombre(), producto.getStock(), item.getCantidad()));
            }

            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad()));
            DetallePedido detalle = DetallePedido.builder()
                    .pedido(pedido)
                    .producto(producto)
                    .cantidad(item.getCantidad())
                    .subtotal(subtotal)
                    .build();

            detallePedidoDAO.save(detalle);
            pedido.getDetalles().add(detalle);

            // Descuento atómico de inventario en tiempo real
            producto.setStock(producto.getStock() - item.getCantidad());
            productoDAO.save(producto);

            totalAcumulado = totalAcumulado.add(subtotal);
        }

        if (totalAcumulado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("El total del pedido debe ser mayor a cero.");
        }

        pedido.setTotal(totalAcumulado);
        pedido.setEstado(EstadoPedido.CONFIRMADO);
        return pedidoDAO.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPedidosDeUsuario(String nombreUsuario) {
        Usuario usuario = usuarioDAO.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado: " + nombreUsuario));
        if (usuario.getCliente() == null) {
            return List.of();
        }
        return pedidoDAO.findByClienteIdConDetalles(usuario.getCliente().getIdCliente());
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarTodosLosPedidos() {
        return pedidoDAO.findAllConClienteYDetalles();
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorIdConDetalles(Long idPedido) {
        return pedidoDAO.findByIdConDetalles(idPedido)
                .orElseThrow(() -> new NegocioException("Pedido no encontrado: #" + idPedido));
    }

    /**
     * Permite al administrador gestionar el estado del pedido.
     * Si el pedido se cancela (logística inversa / devolución), concilia y repone el stock automáticamente.
     */
    @Transactional(rollbackFor = Exception.class)
    public Pedido actualizarEstado(Long idPedido, EstadoPedido nuevoEstado) {
        Pedido pedido = buscarPorIdConDetalles(idPedido);
        EstadoPedido estadoAnterior = pedido.getEstado();

        if (estadoAnterior == EstadoPedido.CANCELADO && nuevoEstado != EstadoPedido.CANCELADO) {
            throw new NegocioException("Un pedido cancelado no puede reactivarse directamente.");
        }

        if (estadoAnterior != EstadoPedido.CANCELADO && nuevoEstado == EstadoPedido.CANCELADO) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                Producto producto = productoDAO.findByIdParaActualizar(detalle.getProducto().getIdProducto())
                        .orElseThrow(() -> new NegocioException("Producto no encontrado al reponer stock."));
                producto.setStock(producto.getStock() + detalle.getCantidad());
                productoDAO.save(producto);
            }
        }

        pedido.setEstado(nuevoEstado);
        return pedidoDAO.save(pedido);
    }
}
