package com.ecommercepro.entidad;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad JPA/Hibernate que define el rol de acceso del usuario (ROLE_ADMIN / ROLE_USER).
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "nombre", nullable = false, unique = true, length = 40)
    private String nombre;
}
