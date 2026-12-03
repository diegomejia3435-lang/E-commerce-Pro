package com.ecommercepro.dao;

import com.ecommercepro.entidad.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Patrón DAO para la gestión de credenciales y perfiles de Usuario.
 */
@Repository
public interface UsuarioDAO extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    Optional<Usuario> findByCliente_Email(String email);

    Optional<Usuario> findByCliente_IdCliente(Long idCliente);

    boolean existsByNombreUsuario(String nombreUsuario);
}
