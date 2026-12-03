package com.ecommercepro;

import com.ecommercepro.dao.ProductoDAO;
import com.ecommercepro.dto.ClientePerfilDTO;
import com.ecommercepro.dto.ItemCarritoDTO;
import com.ecommercepro.dto.PreferenciasDTO;
import com.ecommercepro.dto.ProductoMasVendidoDTO;
import com.ecommercepro.entidad.EstadoPedido;
import com.ecommercepro.entidad.Pedido;
import com.ecommercepro.entidad.Producto;
import com.ecommercepro.excepcion.NegocioException;
import com.ecommercepro.servicio.ClienteServicio;
import com.ecommercepro.servicio.PedidoServicio;
import com.ecommercepro.servicio.ReporteServicio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias y de integración (Sección 3.9.3 del Informe ECommerce Pro):
 * Valida reglas de negocio ACID, capa DAO/Hibernate, seguridad RBAC y controladores MVC/Thymeleaf.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EcommerceProIntegrationTest {

    @Autowired
    private PedidoServicio pedidoServicio;

    @Autowired
    private ClienteServicio clienteServicio;

    @Autowired
    private ReporteServicio reporteServicio;

    @Autowired
    private ProductoDAO productoDAO;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("CUS-06: Crear pedido descuenta stock atómicamente y registra totales correctos")
    void crearPedidoDescuentaStockAtomicamente() {
        Producto producto = productoDAO.findAll().get(0);
        int stockInicial = producto.getStock();

        ItemCarritoDTO item = ItemCarritoDTO.builder()
                .idProducto(producto.getIdProducto())
                .cantidad(2)
                .build();

        Pedido pedido = pedidoServicio.crearPedidoParaUsuario("cliente", List.of(item));

        assertThat(pedido.getIdPedido()).isNotNull();
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.CONFIRMADO);
        assertThat(pedido.getTotal()).isEqualByComparingTo(producto.getPrecio().multiply(BigDecimal.valueOf(2)));

        Producto actualizado = productoDAO.findById(producto.getIdProducto()).orElseThrow();
        assertThat(actualizado.getStock()).isEqualTo(stockInicial - 2);

        // Verificar que ReporteDAOImpl (Hibernate EntityManager JPQL) refleja la venta
        List<ProductoMasVendidoDTO> top = reporteServicio.obtenerProductosMasVendidos(5);
        assertThat(top).isNotEmpty();

        // Cancelar el pedido debe reponer el stock automáticamente (logística inversa)
        pedidoServicio.actualizarEstado(pedido.getIdPedido(), EstadoPedido.CANCELADO);
        Producto repuesto = productoDAO.findById(producto.getIdProducto()).orElseThrow();
        assertThat(repuesto.getStock()).isEqualTo(stockInicial);
    }

    @Test
    @DisplayName("CUS-06 FA-01: Stock insuficiente lanza NegocioException y evita sobreventas (rollback ACID)")
    void stockInsuficienteHaceRollback() {
        Producto producto = productoDAO.findAll().get(0);
        int stockInicial = producto.getStock();

        ItemCarritoDTO itemExcesivo = ItemCarritoDTO.builder()
                .idProducto(producto.getIdProducto())
                .cantidad(stockInicial + 50)
                .build();

        assertThatThrownBy(() -> pedidoServicio.crearPedidoParaUsuario("cliente", List.of(itemExcesivo)))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("Stock insuficiente");

        Producto sinCambios = productoDAO.findById(producto.getIdProducto()).orElseThrow();
        assertThat(sinCambios.getStock()).isEqualTo(stockInicial);
    }

    @Test
    @DisplayName("CUS-02, CUS-03, CUS-04: Perfil integrado actualiza preferencias y persiste comentarios")
    void gestionarPerfilPreferenciasYComentarios() {
        PreferenciasDTO prefs = PreferenciasDTO.builder()
                .idioma("Inglés")
                .metodoPago("Yape / Plin")
                .notifEmail(true)
                .notifSms(true)
                .notifPromociones(false)
                .build();

        clienteServicio.actualizarPreferencias("cliente", prefs);
        clienteServicio.agregarComentario("cliente", "Excelente entrega rápida en Ica.");

        ClientePerfilDTO perfil = clienteServicio.obtenerPerfilPorUsuario("cliente");
        assertThat(perfil.getClienteInfo().getIdioma()).isEqualTo("Inglés");
        assertThat(perfil.getClienteInfo().isNotifSms()).isTrue();
        assertThat(perfil.getComentarios()).extracting("texto")
                .contains("Excelente entrega rápida en Ica.");
    }

    @Test
    @DisplayName("MVC Público: Catálogo y Login renderizan correctamente con Thymeleaf")
    void vistasPublicasRenderizanCorrectamente() throws Exception {
        mockMvc.perform(get("/catalogo"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogo"))
                .andExpect(model().attributeExists("productos"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    @WithMockUser(username = "cliente", roles = {"USER"})
    @DisplayName("Seguridad RBAC: Cliente accede a Mi Cuenta pero no al Panel Admin")
    void seguridadRBACParaCliente() throws Exception {
        mockMvc.perform(get("/clientes/mi-perfil"))
                .andExpect(status().isOk())
                .andExpect(view().name("perfil-cliente"));

        mockMvc.perform(get("/admin/panel"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Seguridad RBAC: Administrador accede al Panel y Reportes Gerenciales")
    void seguridadRBACParaAdmin() throws Exception {
        mockMvc.perform(get("/admin/panel"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-panel"));

        mockMvc.perform(get("/admin/reportes"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-reportes"));
    }
}
