package com.ecommercepro.dao;

import com.ecommercepro.entidad.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Patrón DAO para los comentarios y reseñas registrados por los clientes.
 */
@Repository
public interface ComentarioDAO extends JpaRepository<Comentario, Long> {

    List<Comentario> findByClienteInfo_Cliente_IdClienteOrderByFechaDesc(Long idCliente);
}
