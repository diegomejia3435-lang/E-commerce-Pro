package com.ecommercepro.servicio;

import com.ecommercepro.dao.*;
import com.ecommercepro.dto.ClientePerfilDTO;
import com.ecommercepro.dto.PreferenciasDTO;
import com.ecommercepro.entidad.Cliente;
import com.ecommercepro.entidad.ClienteInfo;
import com.ecommercepro.entidad.Comentario;
import com.ecommercepro.entidad.Pedido;
import com.ecommercepro.entidad.Usuario;
import com.ecommercepro.excepcion.NegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Capa de Servicio para el portal Mi Cuenta (CUS-02, CUS-03, CUS-04) y gestión de clientes (CUS-08).
 */
@Service
@RequiredArgsConstructor
public class ClienteServicio {

    private final ClienteDAO clienteDAO;
    private final UsuarioDAO usuarioDAO;
    private final ClienteInfoDAO clienteInfoDAO;
    private final ComentarioDAO comentarioDAO;
    private final PedidoDAO pedidoDAO;

    @Transactional(readOnly = true)
    public ClientePerfilDTO obtenerPerfilPorUsuario(String nombreUsuario) {
        Usuario usuario = usuarioDAO.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado: " + nombreUsuario));

        if (usuario.getCliente() == null) {
            throw new NegocioException("El usuario no cuenta con un perfil de cliente asociado.");
        }
        return construirPerfilDTO(usuario.getCliente());
    }

    @Transactional(readOnly = true)
    public ClientePerfilDTO obtenerPerfilPorClienteId(Long idCliente) {
        Cliente cliente = clienteDAO.findById(idCliente)
                .orElseThrow(() -> new NegocioException("Cliente no encontrado: " + idCliente));
        return construirPerfilDTO(cliente);
    }

    private ClientePerfilDTO construirPerfilDTO(Cliente cliente) {
        ClienteInfo info = clienteInfoDAO.findByCliente_IdCliente(cliente.getIdCliente())
                .orElseGet(() -> ClienteInfo.builder()
                        .cliente(cliente)
                        .idioma("Español")
                        .metodoPago("Tarjeta de Crédito")
                        .notifEmail(true)
                        .notifSms(false)
                        .notifPromociones(true)
                        .build());

        List<Pedido> pedidos = pedidoDAO.findByClienteIdConDetalles(cliente.getIdCliente());
        List<Comentario> comentarios = comentarioDAO
                .findByClienteInfo_Cliente_IdClienteOrderByFechaDesc(cliente.getIdCliente());

        return ClientePerfilDTO.builder()
                .cliente(cliente)
                .clienteInfo(info)
                .pedidos(pedidos)
                .comentarios(comentarios)
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    public ClienteInfo actualizarPreferencias(String nombreUsuario, PreferenciasDTO dto) {
        Usuario usuario = usuarioDAO.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado: " + nombreUsuario));
        Cliente cliente = usuario.getCliente();
        if (cliente == null) {
            throw new NegocioException("No existe un cliente vinculado a la sesión actual.");
        }

        ClienteInfo info = clienteInfoDAO.findByCliente_IdCliente(cliente.getIdCliente())
                .orElseGet(() -> ClienteInfo.builder().cliente(cliente).build());

        info.setIdioma(dto.getIdioma() != null && !dto.getIdioma().isBlank() ? dto.getIdioma() : "Español");
        info.setMetodoPago(dto.getMetodoPago() != null && !dto.getMetodoPago().isBlank()
                ? dto.getMetodoPago() : "Tarjeta de Crédito");
        info.setNotifEmail(dto.isNotifEmail());
        info.setNotifSms(dto.isNotifSms());
        info.setNotifPromociones(dto.isNotifPromociones());

        return clienteInfoDAO.save(info);
    }

    @Transactional(rollbackFor = Exception.class)
    public Comentario agregarComentario(String nombreUsuario, String texto) {
        if (texto == null || texto.isBlank()) {
            throw new NegocioException("Debe escribir un comentario antes de enviarlo.");
        }

        Usuario usuario = usuarioDAO.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado: " + nombreUsuario));
        Cliente cliente = usuario.getCliente();
        if (cliente == null) {
            throw new NegocioException("No existe un cliente vinculado a la sesión actual.");
        }

        ClienteInfo info = clienteInfoDAO.findByCliente_IdCliente(cliente.getIdCliente())
                .orElseGet(() -> clienteInfoDAO.save(ClienteInfo.builder().cliente(cliente).build()));

        Comentario comentario = Comentario.builder()
                .clienteInfo(info)
                .texto(texto.trim())
                .fecha(LocalDateTime.now())
                .build();

        return comentarioDAO.save(comentario);
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarTodosLosClientes() {
        return clienteDAO.findAll();
    }

    @Transactional(rollbackFor = Exception.class)
    public void eliminarCliente(Long idCliente) {
        Cliente cliente = clienteDAO.findById(idCliente)
                .orElseThrow(() -> new NegocioException("Cliente no encontrado: " + idCliente));

        List<Pedido> pedidos = pedidoDAO.findByClienteIdConDetalles(idCliente);
        if (!pedidos.isEmpty()) {
            throw new NegocioException(
                    "No se puede eliminar al cliente '" + cliente.getNombre() + "' porque posee pedidos registrados.");
        }

        usuarioDAO.findByCliente_IdCliente(idCliente).ifPresent(usuario -> {
            boolean esAdmin = usuario.getRoles().stream()
                    .anyMatch(r -> "ROLE_ADMIN".equals(r.getNombre()));
            if (esAdmin) {
                throw new NegocioException("No se puede eliminar un perfil vinculado a un Administrador.");
            }
            usuarioDAO.delete(usuario);
        });

        clienteDAO.delete(cliente);
    }
}
