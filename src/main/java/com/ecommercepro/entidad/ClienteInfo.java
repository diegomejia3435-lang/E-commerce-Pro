package com.ecommercepro.entidad;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA/Hibernate que almacena las preferencias personalizadas y comentarios del Cliente
 * en MySQL (tabla 'clientes_info'), cumpliendo con RF-02, RF-03, RF-04 y RF-05.
 */
@Entity
@Table(name = "clientes_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"cliente", "comentarios"})
public class ClienteInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false, unique = true)
    private Cliente cliente;

    @Column(name = "idioma", length = 40)
    @Builder.Default
    private String idioma = "Español";

    @Column(name = "metodo_pago", length = 60)
    @Builder.Default
    private String metodoPago = "Tarjeta de Crédito";

    @Column(name = "notif_email", nullable = false)
    @Builder.Default
    private boolean notifEmail = true;

    @Column(name = "notif_sms", nullable = false)
    @Builder.Default
    private boolean notifSms = false;

    @Column(name = "notif_promociones", nullable = false)
    @Builder.Default
    private boolean notifPromociones = true;

    @OneToMany(mappedBy = "clienteInfo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("fecha DESC")
    @Builder.Default
    private List<Comentario> comentarios = new ArrayList<>();
}
