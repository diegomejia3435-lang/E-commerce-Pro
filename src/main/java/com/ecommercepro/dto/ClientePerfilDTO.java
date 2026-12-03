package com.ecommercepro.dto;

import com.ecommercepro.entidad.Cliente;
import com.ecommercepro.entidad.ClienteInfo;
import com.ecommercepro.entidad.Comentario;
import com.ecommercepro.entidad.Pedido;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO consolidado que agrupa la información completa del perfil del cliente
 * (datos personales, historial de pedidos, preferencias y comentarios) para CUS-02 y CUS-08.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientePerfilDTO {

    private Cliente cliente;
    private ClienteInfo clienteInfo;
    private List<Pedido> pedidos;
    private List<Comentario> comentarios;
}
