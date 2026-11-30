# El Bajón del Gorila — Backend

Backend desarrollado para **El Bajón del Gorila**, una aplicación web de comida rápida que permite realizar pedidos y administrar productos, categorías, usuarios e inventario.

Proyecto desarrollado para la asignatura **Fullstack II**.

## Tecnologías utilizadas

- Java 21
- Spring Boot 4.1.2
- Spring Security
- Spring Data JPA / Hibernate
- MySQL
- JWT para autenticación
- Maven
- Swagger / OpenAPI

## Funcionalidades

### Autenticación y usuarios
- Registro e inicio de sesión.
- Autenticación mediante JWT.
- Roles de administrador, vendedor y cliente.
- Gestión de usuarios y perfiles.
- Creación automática del administrador principal.

### Productos y categorías
- Crear, listar, actualizar y eliminar productos.
- Administrar categorías.
- Controlar stock y estado de los productos.
- Configurar promociones y descuentos.
- Subir imágenes de productos.
- Inicializar productos de ejemplo automáticamente.

### Pedidos
- Registrar pedidos.
- Consultar pedidos realizados.
- Gestionar pedidos según los permisos de cada usuario.

## Requisitos

Para ejecutar el proyecto se necesita:

- Java 21.
- MySQL.
- Puerto 8080 disponible.
- Base de datos `bajon_del_gorila`.

## Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/sigridRiquelme/Bajon_del_gorila_Backend.git
```

### 2. Abrir el proyecto

```bash
cd Bajon_del_gorila_Backend
```

### 3. Crear la base de datos

Ejecutar en MySQL:

```sql
CREATE DATABASE IF NOT EXISTS bajon_del_gorila;
```

### 4. Configurar variables de entorno

El backend utiliza dos variables de entorno:

- `DB_PASSWORD`: contraseña del usuario de MySQL.
- `JWT_SECRET`: clave secreta utilizada para firmar y verificar los tokens JWT.

En PowerShell:

```powershell
$env:DB_PASSWORD='TU_CONTRASENA_MYSQL'
$env:JWT_SECRET='TU_CLAVE_JWT_SEGURA_DE_AL_MENOS_32_BYTES'
```

La clave JWT debe ser suficientemente larga y mantenerse privada.

### 5. Ejecutar el backend

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La API estará disponible en:

`http://localhost:8080`

## Configuración

Archivo: `src/main/resources/application.properties`

```properties
spring.application.name=backend

spring.datasource.url=jdbc:mysql://localhost:3306/bajon_del_gorila
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

jwt.secret=${JWT_SECRET}

spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB

app.upload.productos-dir=uploads/productos
```

Las tablas se gestionan mediante JPA / Hibernate.

## Datos iniciales

El proyecto incluye un `DataInitializer` que se ejecuta al iniciar Spring Boot.

Este inicializador permite:

- Crear el administrador principal si todavía no existe.
- Crear las categorías necesarias.
- Agregar cuatro productos iniciales.
- Copiar sus imágenes a la carpeta de almacenamiento.
- Evitar la creación de productos duplicados por nombre.

### Productos iniciales

| Producto | Categoría | Precio | Promoción |
|---|---|---:|---|
| Papas Supremas | Papas fritas | $12.000 | 10 % |
| Bebida en lata | Bebidas | $1.500 | No |
| Fajita Italiana | Fajitas | $6.000 | No |
| Hamburguesa Gorila | Hamburguesas | $6.000 | No |

Cada producto se crea con un stock inicial de 20 unidades.

El precio de Papas Supremas con descuento es de **$10.800**.

## Imágenes de productos

Las imágenes cargadas mediante la aplicación se guardan en:

```text
uploads/productos/
```

Las imágenes de los productos iniciales se encuentran en:

```text
src/main/resources/productos-iniciales/
```

El backend permite subir imágenes JPG, PNG y WEBP de hasta 5 MB.

## Documentación de la API

Swagger UI:

http://localhost:8080/swagger-ui/index.html

### Endpoints principales

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/v1/auth/register` | Registrar cliente |
| POST | `/api/v1/auth/login` | Iniciar sesión |
| GET | `/api/v1/productos` | Listar productos |
| GET | `/api/v1/productos/{idProducto}` | Buscar producto |
| GET | `/api/v1/productos/promociones` | Consultar promociones |
| POST | `/api/v1/productos` | Crear producto |
| PUT | `/api/v1/productos/{idProducto}` | Actualizar producto |
| DELETE | `/api/v1/productos/{idProducto}` | Eliminar producto |
| GET | `/api/v1/categorias` | Listar categorías |
| POST | `/api/v1/categorias` | Crear categoría |
| POST | `/api/v1/productos/imagenes` | Subir imagen |
| POST | `/api/v1/pedidos` | Registrar pedido |

Las operaciones protegidas requieren autenticación y los permisos correspondientes.


## Estructura del backend

La aplicación está organizada en una arquitectura por capas.

```text
src/
└── main/
    ├── java/
    │   └── cl/bajondelgorila/backend/
    │       ├── config/
    │       ├── controller/
    │       ├── dto/
    │       ├── model/
    │       ├── repository/
    │       ├── security/
    │       └── service/
    │
    └── resources/
        ├── application.properties
        └── productos-iniciales/
```

### Arquitectura

El backend utiliza una arquitectura por capas:

**Controller → Service → Repository → MySQL**

- **Controller:** recibe las peticiones HTTP.
- **Service:** contiene la lógica de negocio.
- **Repository:** realiza las operaciones sobre la base de datos mediante JPA.
- **Model:** representa las entidades del sistema.
- **DTO:** permite transferir datos entre el cliente y el backend.
- **Config:** contiene configuraciones e inicialización.
- **Security:** gestiona la autenticación mediante JWT.

