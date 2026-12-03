package com.ecommercepro.dao;

import com.ecommercepro.entidad.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Patrón DAO para la gestión de persistencia de la entidad Cliente sobre MySQL mediante Hibernate/JPA.
 */
@Repository
public interface ClienteDAO extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByEmail(String email);

    boolean existsByEmail(String email);
}
