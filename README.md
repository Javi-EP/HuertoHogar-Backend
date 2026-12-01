# HuertoHogar — Backend

API REST del catálogo de productos construida con **Spring Boot 4.2.0** y **Java 21**.

## Requisitos

- JDK 21 (variable `JAVA_HOME` configurada).
- MySQL 8 con una base de datos llamada `huertohogar` (la URL incluye `createDatabaseIfNotExist=true`).
- Node 24 y Chrome solo si se ejecutan las pruebas del frontend.

## Configuración

Los valores de conexión se leen de variables de entorno, con valores por defecto para desarrollo local:

| Variable | Valor por defecto |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/huertohogar?createDatabaseIfNotExist=true&...` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | `root` |
| `HUERTOHOGAR_SEED` | `true` (carga los datos iniciales si la tabla está vacía) |
| `JWT_SECRET` | clave de desarrollo en Base64 (mínimo 256 bits; **cambiar en producción**) |
| `JWT_EXPIRATION_MS` | `3600000` (el token dura 1 hora) |
| `ADMIN_EMAIL` | `admin@huertohogar.cl` |
| `ADMIN_PASSWORD` | `Admin123!` |

Ejemplo:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "tu_password"
.\mvnw.cmd spring-boot:run
```

Hibernate crea/actualiza las tablas con `spring.jpa.hibernate.ddl-auto=update`.

## Endpoints

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| POST | `/api/auth/registro` | Crea un usuario con `ROLE_USER` y devuelve un token | Público |
| POST | `/api/auth/login` | Valida email y contraseña y devuelve un token | Público |
| GET | `/api/auth/me` | Datos del usuario dueño del token | Con token |
| GET | `/api/productos` | Lista activos; filtros opcionales `categoriaId`, `nombre`, `activo` | Público |
| GET | `/api/productos/{id}` | Detalle de un producto | Público |
| POST | `/api/productos` | Crear producto | `ROLE_ADMIN` |
| PUT | `/api/productos/{id}` | Actualizar producto | `ROLE_ADMIN` |
| DELETE | `/api/productos/{id}` | Borrado lógico (`activo=false`) | `ROLE_ADMIN` |
| GET | `/api/categorias` | Listar categorías | Público |
| GET | `/api/categorias/{id}` | Detalle de categoría | Público |
| POST | `/api/categorias` | Crear categoría | `ROLE_ADMIN` |
| PUT | `/api/categorias/{id}` | Actualizar categoría | `ROLE_ADMIN` |
| DELETE | `/api/categorias/{id}` | Eliminar categoría (sin productos asociados) | `ROLE_ADMIN` |

Códigos de respuesta: `200`, `201`, `204`, `400` (validación o reglas de negocio), `401` (sin token, token inválido/expirado o credenciales incorrectas), `403` (el rol no tiene permiso) y `404` (recurso no encontrado).

## Seguridad (JWT y roles)

- **Spring Security** stateless (sin sesión) con tokens **JWT** firmados con HMAC-SHA256 (librería `jjwt`).
- El token incluye el email del usuario (`sub`), sus roles (`roles`), fecha de emisión y de expiración.
- Los roles son `ROLE_ADMIN` y `ROLE_USER` (tablas `roles`, `usuarios` y `usuario_roles`). Las contraseñas se guardan cifradas con **BCrypt**.
- Al iniciar se crean los roles y un administrador por defecto (`admin@huertohogar.cl` / `Admin123!`, configurable con `ADMIN_EMAIL` y `ADMIN_PASSWORD`).
- Los registros nuevos reciben `ROLE_USER`.

Uso del token:

```http
POST /api/auth/login
Content-Type: application/json

{ "email": "admin@huertohogar.cl", "password": "Admin123!" }
```

La respuesta trae `token`, `tipo` (`Bearer`), `expiraEn` (ms), `id`, `nombre`, `email` y `roles`. Las rutas protegidas se llaman con el header:

```http
Authorization: Bearer <token>
```

**En Swagger:** ejecutar `POST /api/auth/login`, copiar el `token`, presionar el botón **Authorize** (candado) y pegarlo (sin escribir "Bearer"). Los endpoints con candado envían el token automáticamente.

Código principal: `config/SecurityConfig.java`, `security/JwtService.java`, `security/JwtAuthenticationFilter.java`, `security/UsuarioDetailsService.java`, `controller/AuthController.java` y `service/AuthService.java`.

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

## Datos iniciales

Al arrancar con `HUERTOHOGAR_SEED=true` y la tabla de productos vacía, se cargan las 4 categorías y los 9 productos del catálogo original (`Frutas Frescas`, `Verduras Orgánicas`, `Productos Orgánicos`, `Productos Lácteos`) con sus precios y rutas de imagen `/img/...`.

## Pruebas

```powershell
.\mvnw.cmd clean test
```

Las pruebas usan H2 en memoria y desactivan el sembrado de datos.

La captura de Swagger para el documento de integración está en
`backend/docs/swagger-ui.png`.

## Coordinación con el equipo

- **Integrante 2 (JWT):** implementado. `GET /api/productos/**` y `GET /api/categorias/**` son públicas; `POST`, `PUT` y `DELETE` solo para `ROLE_ADMIN`.
- **Integrante 3 (frontend):** guardar el `token` del login y enviarlo como `Authorization: Bearer <token>` en las peticiones de creación, edición y borrado.
- **Integrante 3 (frontend):** el servicio `frontend/src/services/productoService.js` consume esta API y mapea `id → codigo`, `categoria.nombre → categoria` e `imagenUrl → imagen`.
- **Integrante 4:** las entidades `Producto` y `Categoria` se documentan en Swagger; tomar capturas de la interfaz para el documento de integración.

## CORS

`CorsConfig` habilita `http://localhost:3000` (Create React App) y `http://localhost:5173` (Vite) para `/api/**`.
