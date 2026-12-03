package com.ecommercepro.dao;

import com.ecommercepro.entidad.ClienteInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Patrón DAO para las preferencias extendidas del cliente (ClienteInfo).
 */
@Repository
public interface ClienteInfoDAO extends JpaRepository<ClienteInfo, Long> {

    Optional<ClienteInfo> findByCliente_IdCliente(Long idCliente);
}
