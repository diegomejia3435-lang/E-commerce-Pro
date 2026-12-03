package com.ecommercepro.servicio;

import com.ecommercepro.dao.ClienteDAO;
import com.ecommercepro.dao.ClienteInfoDAO;
import com.ecommercepro.dao.RolDAO;
import com.ecommercepro.dao.UsuarioDAO;
import com.ecommercepro.dto.RegistroUsuarioDTO;
import com.ecommercepro.entidad.Cliente;
import com.ecommercepro.entidad.ClienteInfo;
import com.ecommercepro.entidad.Rol;
import com.ecommercepro.entidad.Usuario;
import com.ecommercepro.excepcion.NegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

/**
 * Capa de Servicio encargada del registro de cuentas y asignación de roles por defecto.
 */
@Service
@RequiredArgsConstructor
public class AutenticacionServicio {

    private final UsuarioDAO usuarioDAO;
    private final ClienteDAO clienteDAO;
    private final ClienteInfoDAO clienteInfoDAO;
    private final RolDAO rolDAO;
    private final PasswordEncoder passwordEncoder;

    @Transactional(rollbackFor = Exception.class)
    public Usuario registrarCliente(RegistroUsuarioDTO dto) {
        String username = dto.getNombreUsuario().trim();
        String email = dto.getEmail().trim().toLowerCase();

        if (usuarioDAO.existsByNombreUsuario(username)) {
            throw new NegocioException("El nombre de usuario '" + username + "' ya se encuentra registrado.");
        }
        if (clienteDAO.existsByEmail(email)) {
            throw new NegocioException("El correo electrónico '" + email + "' ya se encuentra asociado a otra cuenta.");
        }

        Rol rolUser = rolDAO.findByNombre("ROLE_USER")
                .orElseGet(() -> rolDAO.save(Rol.builder().nombre("ROLE_USER").build()));

        Cliente cliente = Cliente.builder()
                .nombre(dto.getNombre().trim())
                .email(email)
                .telefono(dto.getTelefono() != null ? dto.getTelefono().trim() : null)
                .fechaRegistro(LocalDate.now())
                .build();
        cliente = clienteDAO.save(cliente);

        ClienteInfo info = ClienteInfo.builder()
                .cliente(cliente)
                .idioma("Español")
                .metodoPago("Tarjeta de Crédito")
                .notifEmail(true)
                .notifSms(false)
                .notifPromociones(true)
                .build();
        clienteInfoDAO.save(info);

        Usuario usuario = Usuario.builder()
                .nombreUsuario(username)
                .contrasena(passwordEncoder.encode(dto.getContrasena()))
                .habilitado(true)
                .cliente(cliente)
                .roles(Set.of(rolUser))
                .build();

        return usuarioDAO.save(usuario);
    }
}
