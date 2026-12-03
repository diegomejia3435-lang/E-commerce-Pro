package com.ecommercepro.entidad;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Entidad JPA/Hibernate encargada de las credenciales de autenticación y roles (RBAC).
 */
@Entity
@Table(name = "usuarios", indexes = {
        @Index(name = "idx_usuarios_username", columnList = "nombre_usuario")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"contrasena", "cliente", "roles"})
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 80)
    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 80)
    private String nombreUsuario;

    @NotBlank
    @Column(name = "contrasena", nullable = false, length = 255)
    private String contrasena;

    @Column(name = "habilitado", nullable = false)
    @Builder.Default
    private boolean habilitado = true;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_id", unique = true)
    private Cliente cliente;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuarios_roles",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "rol_id")
    )
    @Builder.Default
    private Set<Rol> roles = new HashSet<>();
}
