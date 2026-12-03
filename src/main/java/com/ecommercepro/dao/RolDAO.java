package com.ecommercepro.dao;

import com.ecommercepro.entidad.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Patrón DAO para la entidad Rol.
 */
@Repository
public interface RolDAO extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(String nombre);
}
