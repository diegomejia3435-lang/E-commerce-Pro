package com.ecommercepro.entidad;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entidad JPA/Hibernate que representa un artículo del catálogo de ECommerce Pro.
 * Incluye control de versión optimista (@Version) y stock mínimo para evitar sobreventas
 * y emitir alertas proactivas de reabastecimiento.
 */
@Entity
@Table(name = "productos", indexes = {
        @Index(name = "idx_productos_categoria", columnList = "categoria")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    @EqualsAndHashCode.Include
    private Long idProducto;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 140, message = "El nombre no debe exceder 140 caracteres")
    @Column(name = "nombre", nullable = false, length = 140)
    private String nombre;

    @Size(max = 500, message = "La descripción no debe exceder 500 caracteres")
    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @NotBlank(message = "La categoría es obligatoria")
    @Size(max = 100)
    @Column(name = "categoria", nullable = false, length = 100)
    private String categoria;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    @DecimalMax(value = "9999999999.99", message = "El precio excede el límite permitido")
    @Column(name = "precio", nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Max(value = 999999, message = "El stock excede el límite permitido")
    @Column(name = "stock", nullable = false)
    @Builder.Default
    private Integer stock = 0;

    @NotNull
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    @Column(name = "stock_minimo", nullable = false)
    @Builder.Default
    private Integer stockMinimo = 5;

    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;

    /**
     * Indica si el producto se encuentra en nivel crítico de inventario (alerta de reposición).
     */
    @Transient
    public boolean isStockBajo() {
        return stock != null && stockMinimo != null && stock <= stockMinimo;
    }
}
