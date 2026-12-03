package com.ecommercepro.entidad;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad JPA/Hibernate que persiste los comentarios o reseñas del cliente sobre el servicio.
 */
@Entity
@Table(name = "comentarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "clienteInfo")
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_info_id", nullable = false)
    private ClienteInfo clienteInfo;

    @NotBlank(message = "El comentario no puede estar vacío")
    @Size(max = 600, message = "El comentario no puede superar los 600 caracteres")
    @Column(name = "texto", nullable = false, length = 600)
    private String texto;

    @Column(name = "fecha", nullable = false)
    @Builder.Default
    private LocalDateTime fecha = LocalDateTime.now();
}
