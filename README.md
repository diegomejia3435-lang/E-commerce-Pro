# ECommerce Pro — Sistema Integral de Gestión Logística y Comercial (3er Avance)

Prototipo funcional del proyecto académico **"Análisis, Diseño e Implementación de un Sistema Integral de Gestión Logística y Comercial para ECommerce Pro - 2026"** (Universidad Tecnológica del Perú — Curso: *Análisis y Diseño de Sistemas de Información*).

El sistema resuelve la desintegración entre la tienda online y el inventario físico mediante **actualización atómica de stock en tiempo real (transacciones ACID + bloqueo pesimista)**, eliminando sobreventas durante picos de demanda.

---

## 1. Requisitos del Sistema y Versiones Utilizadas

Para ejecutar este proyecto en cualquier ordenador tras descargarlo desde GitHub, asegúrate de contar con los siguientes componentes:

| Componente | Versión exacta usada en desarrollo | Compatibilidad / Notas |
| :--- | :--- | :--- |
| **Java Development Kit (JDK)** | **OpenJDK 21.0.11 LTS** (Microsoft Build) | Compatible con cualquier **JDK 21 LTS** (Microsoft OpenJDK, Eclipse Temurin, Oracle JDK o Amazon Corretto). |
| **Spring Boot** | **3.5.14** | Gestionado automáticamente por Maven (`pom.xml`). |
| **Servidor Web (Apache Tomcat)** | **Apache Tomcat 10.1.x (Embebido)** | **No requiere instalación manual.** Spring Boot (`spring-boot-starter-web`) incluye y levanta Tomcat automáticamente en el puerto `8080`. |
| **ORM / Persistencia** | **Hibernate ORM 6.6.49** + Spring Data JPA | Gestionado automáticamente por Maven (`spring-boot-starter-data-jpa`). |
| **Motor de Base de Datos** | **MySQL Community Server 8.0.44** | Compatible con **MySQL Server 8.0.x** (puerto `3306`, servicio `MySQL80` en ejecución). |
| **Cliente Visual de BD (Opcional)** | **MySQL Workbench 8.0 CE** | Recomendado para inspeccionar tablas, registros y relaciones, o ejecutar el script SQL manualmente. |
| **Gestor de Dependencias** | **Apache Maven 3.9.11** | Compatible con **Maven 3.9+** (IntelliJ IDEA ya trae Maven integrado). |
| **Motor de Plantillas (Vistas)** | **Thymeleaf 3.1** + `thymeleaf-extras-springsecurity6` | Renderizado del lado del servidor (HTML5 + CSS3 responsivo). |
| **Seguridad** | **Spring Security 6** (BCrypt + RBAC) | Autenticación y autorización por roles (`ROLE_USER` y `ROLE_ADMIN`). |
| **IDE Recomendado** | **IntelliJ IDEA 2026.1** | También funciona en Eclipse / Spring Tool Suite (STS) o VS Code (con *Extension Pack for Java*). |
| **Control de Versiones** | **Git 2.x** | Para clonar el repositorio. |

> **Importante sobre Lombok:** El proyecto utiliza **Project Lombok**. Si usas IntelliJ IDEA o Eclipse, asegúrate de tener habilitado **Annotation Processing** (*Settings -> Build, Execution, Deployment -> Compiler -> Annotation Processors -> Enable annotation processing*). En Maven (`pom.xml`) ya está configurado el `annotationProcessorPaths` para compilar sin pasos extra desde consola.

---

## 2. Arquitectura y Patrones de Diseño Implementados

La estructura del software implementa los tres patrones de diseño requeridos:

### A. Patrón de Capas (Layered Architecture)
1. **Capa de Presentación (Vista):** `src/main/resources/templates/` y `src/main/resources/static/css/styles.css`.
2. **Capa de Controladores:** `com.ecommercepro.controlador` — recibe peticiones HTTP, valida entradas y coordina las vistas.
3. **Capa de Servicio (Lógica de Negocio):** `com.ecommercepro.servicio` — ejecuta reglas de negocio, validaciones y transacciones ACID (`@Transactional`).
4. **Capa de Acceso a Datos (DAO):** `com.ecommercepro.dao` y `com.ecommercepro.dao.impl` — aísla el acceso a MySQL mediante Hibernate/JPA.
5. **Capa de Entidades / Modelo:** `com.ecommercepro.entidad` y `com.ecommercepro.dto`.
6. **Capa Transversal de Seguridad y Configuración:** `com.ecommercepro.config` (`SeguridadConfig`, `RedireccionPorRol`, `DataInitializer`).

### B. Patrón MVC (Modelo - Vista - Controlador)
- **Modelo:** Entidades JPA/Hibernate (`Cliente`, `Usuario`, `Rol`, `Producto`, `Pedido`, `DetallePedido`, `ClienteInfo`, `Comentario`) y DTOs (`ClientePerfilDTO`, `ItemCarritoDTO`, `PreferenciasDTO`, `RegistroUsuarioDTO`, `ResumenDashboardDTO`, `ProductoMasVendidoDTO`).
- **Vista:** Plantillas Thymeleaf (`catalogo.html`, `login.html`, `registro.html`, `carrito.html`, `perfil-cliente.html`, `mis-pedidos.html`, `admin-panel.html`, `admin-productos.html`, `admin-pedidos.html`, `admin-pedido-detalle.html`, `admin-clientes.html`, `admin-cliente-detalle.html`, `admin-reportes.html`).
- **Controlador:** `AutenticacionControlador`, `ProductoControlador`, `CarritoControlador`, `PedidoControlador`, `ClientePerfilControlador`, `AdminControlador`, `ReporteControlador`.

### C. Patrón DAO (Data Access Object)
- Interfaces DAO en `com.ecommercepro.dao`: `ClienteDAO`, `UsuarioDAO`, `RolDAO`, `ProductoDAO`, `PedidoDAO`, `DetallePedidoDAO`, `ClienteInfoDAO`, `ComentarioDAO`.
  - `ProductoDAO` implementa bloqueo pesimista (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) para garantizar integridad de stock ante compras concurrentes.
- Implementación DAO explícita con Hibernate `EntityManager` (JPQL) en `com.ecommercepro.dao.impl.ReporteDAOImpl` para reportes gerenciales (top productos más vendidos, ingresos por categoría y por período).

---

## 3. Guía Paso a Paso para Instalar y Ejecutar el Proyecto

### Paso 1: Clonar el repositorio
```bash
git clone https://github.com/diegomejia3435-lang/E-commerce-Pro.git
cd E-commerce-Pro
```

### Paso 2: Verificar que MySQL Server 8.0 esté ejecutándose
- En **Windows**, abre `services.msc` y confirma que el servicio **`MySQL80`** esté en estado **En ejecución** (puerto `3306`).
- También puedes comprobarlo abriendo **MySQL Workbench** y conectándote a tu instancia local (`localhost:3306`).

### Paso 3: Configurar credenciales de MySQL
Abre el archivo `src/main/resources/application.properties` y verifica o cambia el usuario y contraseña por los de tu instalación local de MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_pro?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima
spring.datasource.username=root
spring.datasource.password=1234
```

- **Creación automática de la base de datos y tablas:** Gracias a `createDatabaseIfNotExist=true` y `spring.jpa.hibernate.ddl-auto=update`, al arrancar la aplicación **Spring Boot + Hibernate crearán automáticamente** la base de datos `ecommerce_pro` y sus 9 tablas (`clientes`, `roles`, `usuarios`, `usuarios_roles`, `productos`, `pedidos`, `detalle_pedido`, `clientes_info`, `comentarios`).
- **Opción manual (si prefieres crear el esquema antes):** Puedes abrir y ejecutar el archivo `database/ecommerce_pro_mysql.sql` en **MySQL Workbench**.

### Paso 4: Ejecutar la aplicación

#### Opción A — Desde IntelliJ IDEA (Recomendado)
1. Abre la carpeta del proyecto clonado en **IntelliJ IDEA** (*File -> Open*).
2. Espera a que Maven descargue las dependencias del `pom.xml`.
3. Verifica en *File -> Project Structure -> Project* que el **SDK** sea **JDK 21**.
4. Abre `src/main/java/com/ecommercepro/EcommerceProApplication.java` y haz clic en **Run** (▶).

#### Opción B — Desde la terminal (Maven)
Asegúrate de tener `JAVA_HOME` apuntando a tu JDK 21 y ejecuta:
```bash
mvn spring-boot:run
```

### Paso 5: Acceder en el navegador
Cuando veas en consola `Tomcat started on port 8080`, abre tu navegador en:

- **Tienda / Catálogo público:** `http://localhost:8080`
- **Iniciar Sesión:** `http://localhost:8080/login`
- **Crear Cuenta:** `http://localhost:8080/registro`

---

## 4. Cuentas Demo Preconfiguradas

Al iniciar por primera vez con las tablas vacías, la clase `DataInitializer` carga automáticamente los roles, un catálogo inicial de 6 productos (celulares, accesorios y electrónicos) y dos cuentas listas para pruebas:

| Rol | Usuario | Contraseña | Redirección al iniciar sesión |
| :--- | :--- | :--- | :--- |
| **Administrador** (`ROLE_ADMIN`) | `admin` | `admin123` | `/admin/panel` |
| **Cliente** (`ROLE_USER`) | `cliente` | `cliente123` | `/clientes/mi-perfil` |

---

## 5. Funcionalidades Cubiertas (Casos de Uso del Sistema)

- **CUS-01 / CUS-11:** Inicio de sesión con BCrypt, registro de nuevos clientes y cierre de sesión con redirección por rol.
- **CUS-02 / CUS-03 / CUS-04:** Portal **Mi Cuenta** integrado (datos personales, historial de pedidos, actualización de preferencias de idioma/pago/notificaciones y publicación de comentarios).
- **CUS-05 / CUS-06:** Carrito de compras, consulta de **Mis Pedidos** y confirmación transaccional ACID (`@Transactional` + bloqueo pesimista de stock en `PedidoServicio`).
- **CUS-07:** Gestión CRUD completa de productos con alertas visuales de stock mínimo.
- **CUS-08:** Gestión de clientes (listado, vista consolidada `Ver Info` con preferencias/comentarios/pedidos y eliminación controlada).
- **CUS-09:** Gestión de pedidos (detalle completo, cambio de estado y reposición automática de stock al cancelar un pedido).
- **CUS-10:** Reportes gerenciales (ingresos por rango de fechas, top productos más vendidos, ingresos por categoría y alertas de reposición).

---

## 6. Ejecutar Pruebas Automatizadas

El proyecto incluye pruebas de integración con **JUnit 5 + Spring Boot Test + MockMvc + H2 (en modo compatibilidad MySQL)** que no alteran tu base de datos MySQL local:

```bash
mvn test
```

Las pruebas verifican:
- Descuento atómico de stock al confirmar pedidos (CUS-06).
- Rollback ACID ante stock insuficiente para evitar sobreventas (CUS-06 FA-01).
- Reposición automática de inventario al cancelar pedidos.
- Persistencia de preferencias y comentarios (CUS-02/03/04).
- Consultas JPQL de `ReporteDAOImpl` (CUS-10).
- Renderizado de vistas Thymeleaf y control de acceso por roles (Spring Security).

---

## 7. Solución de Problemas Comunes

- **Error `Access denied for user 'root'@'localhost'`:** La contraseña en `src/main/resources/application.properties` no coincide con la de tu MySQL Server local. Actualiza `spring.datasource.password` con tu contraseña real.
- **Error `Communications link failure`:** El servicio `MySQL80` no está iniciado o escucha en un puerto distinto al `3306`. Inicia el servicio en Windows (`services.msc`).
- **Error `Web server failed to start. Port 8080 was already in use`:** Otro proceso ocupa el puerto `8080`. Cambia `server.port=8081` en `application.properties` o detén el proceso previo.
- **Error de versión de Java (`UnsupportedClassVersionError`):** Verifica que tu IDE y `JAVA_HOME` estén usando **JDK 21**.
