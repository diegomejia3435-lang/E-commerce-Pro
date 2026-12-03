package com.ecommercepro.config;

import com.ecommercepro.dao.*;
import com.ecommercepro.entidad.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Inicializador de datos semilla para el prototipo ECommerce Pro.
 * Crea automáticamente los roles, cuentas demo (admin y cliente) y catálogo inicial de tecnología móvil
 * si la base de datos MySQL está vacía.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RolDAO rolDAO;
    private final ClienteDAO clienteDAO;
    private final ClienteInfoDAO clienteInfoDAO;
    private final UsuarioDAO usuarioDAO;
    private final ProductoDAO productoDAO;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Rol rolAdmin = rolDAO.findByNombre("ROLE_ADMIN")
                .orElseGet(() -> rolDAO.save(Rol.builder().nombre("ROLE_ADMIN").build()));
        Rol rolUser = rolDAO.findByNombre("ROLE_USER")
                .orElseGet(() -> rolDAO.save(Rol.builder().nombre("ROLE_USER").build()));

        if (!usuarioDAO.existsByNombreUsuario("admin")) {
            Cliente adminCliente = clienteDAO.save(Cliente.builder()
                    .nombre("Administrador General")
                    .email("admin@ecommercepro.pe")
                    .telefono("956100200")
                    .fechaRegistro(LocalDate.now())
                    .build());

            clienteInfoDAO.save(ClienteInfo.builder()
                    .cliente(adminCliente)
                    .idioma("Español")
                    .metodoPago("Transferencia Bancaria")
                    .build());

            usuarioDAO.save(Usuario.builder()
                    .nombreUsuario("admin")
                    .contrasena(passwordEncoder.encode("admin123"))
                    .habilitado(true)
                    .cliente(adminCliente)
                    .roles(Set.of(rolAdmin))
                    .build());
            log.info("Cuenta demo ADMIN creada -> usuario: admin / clave: admin123");
        }

        if (!usuarioDAO.existsByNombreUsuario("cliente")) {
            Cliente demoCliente = clienteDAO.save(Cliente.builder()
                    .nombre("Ulises Alca")
                    .email("cliente@email.com")
                    .telefono("999999999")
                    .fechaRegistro(LocalDate.now())
                    .build());

            clienteInfoDAO.save(ClienteInfo.builder()
                    .cliente(demoCliente)
                    .idioma("Español")
                    .metodoPago("Yape / Plin")
                    .notifEmail(true)
                    .notifSms(false)
                    .notifPromociones(true)
                    .build());

            usuarioDAO.save(Usuario.builder()
                    .nombreUsuario("cliente")
                    .contrasena(passwordEncoder.encode("cliente123"))
                    .habilitado(true)
                    .cliente(demoCliente)
                    .roles(Set.of(rolUser))
                    .build());
            log.info("Cuenta demo CLIENTE creada -> usuario: cliente / clave: cliente123");
        }

        if (productoDAO.count() == 0) {
            List<Producto> catalogoInicial = List.of(
                    Producto.builder()
                            .nombre("Samsung Galaxy S24 Ultra 256GB")
                            .descripcion("Smartphone 5G con pantalla Dynamic AMOLED 2X 6.8\", S-Pen integrado y cámara de 200MP.")
                            .categoria("Celulares")
                            .precio(new BigDecimal("4299.00"))
                            .stock(18)
                            .stockMinimo(5)
                            .imagenUrl("https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?auto=format&fit=crop&w=600&q=80")
                            .build(),
                    Producto.builder()
                            .nombre("iPhone 15 Pro 256GB Titanio")
                            .descripcion("Chip A17 Pro, cuerpo de titanio aeroespacial, sistema de cámaras Pro y puerto USB-C.")
                            .categoria("Celulares")
                            .precio(new BigDecimal("4799.00"))
                            .stock(12)
                            .stockMinimo(5)
                            .imagenUrl("https://images.unsplash.com/photo-1592750475338-74b7b21085ab?auto=format&fit=crop&w=600&q=80")
                            .build(),
                    Producto.builder()
                            .nombre("Xiaomi Redmi Note 13 Pro 5G")
                            .descripcion("Pantalla AMOLED 120Hz, cámara de 200MP OIS y carga turbo de 67W.")
                            .categoria("Celulares")
                            .precio(new BigDecimal("1249.00"))
                            .stock(35)
                            .stockMinimo(8)
                            .imagenUrl("https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=600&q=80")
                            .build(),
                    Producto.builder()
                            .nombre("Audífonos Sony WH-1000XM5")
                            .descripcion("Cancelación activa de ruido líder en la industria, Bluetooth multipunto y hasta 30h de batería.")
                            .categoria("Accesorios")
                            .precio(new BigDecimal("1199.00"))
                            .stock(4)
                            .stockMinimo(5)
                            .imagenUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=600&q=80")
                            .build(),
                    Producto.builder()
                            .nombre("Cargador Rápido Anker GaN 65W")
                            .descripcion("Cargador compacto de 3 puertos (2 USB-C + 1 USB-A) con tecnología PowerIQ 4.0.")
                            .categoria("Accesorios")
                            .precio(new BigDecimal("189.00"))
                            .stock(42)
                            .stockMinimo(10)
                            .imagenUrl("https://images.unsplash.com/photo-1583863788434-e58a36330cf0?auto=format&fit=crop&w=600&q=80")
                            .build(),
                    Producto.builder()
                            .nombre("Tarjeta de Video Zotac RTX 3060 8GB")
                            .descripcion("Tarjeta gráfica NVIDIA GeForce RTX 3060 Twin Edge 8GB GDDR6 para alto rendimiento.")
                            .categoria("Electrónicos")
                            .precio(new BigDecimal("1234.00"))
                            .stock(43)
                            .stockMinimo(5)
                            .imagenUrl("https://images.unsplash.com/photo-1591488320449-011701bb6704?auto=format&fit=crop&w=600&q=80")
                            .build()
            );
            productoDAO.saveAll(catalogoInicial);
            log.info("Catálogo inicial cargado con {} productos.", catalogoInicial.size());
        }
    }
}
