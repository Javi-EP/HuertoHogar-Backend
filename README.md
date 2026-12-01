# HuertoHogar — Backend

API REST del catálogo y pedidos construida con **Spring Boot 4.2.0** y **Java 21**.

## Requisitos

- JDK 21 (variable `JAVA_HOME` configurada).
- No requiere MySQL ni Docker: usa H2 en modo archivo automáticamente.

## Configuración

La base se guarda en `./data/huertohogar` y conserva los datos entre ejecuciones.
El sembrado inicial se controla con `HUERTOHOGAR_SEED`, que por defecto es `true`.

Para iniciar:

```powershell
.\mvnw.cmd spring-boot:run
```

Hibernate crea/actualiza las tablas con `spring.jpa.hibernate.ddl-auto=update`.
La consola H2 está disponible en <http://localhost:8080/h2-console>.
Use la URL JDBC `jdbc:h2:file:./data/huertohogar;MODE=MySQL;AUTO_SERVER=TRUE`, usuario `sa` y contraseña vacía.

## Endpoints

| Método | Ruta | Descripción |
| --- | --- | --- |
| GET | `/api/productos` | Lista activos; filtros opcionales `categoriaId`, `nombre`, `activo` |
| GET | `/api/productos/{id}` | Detalle de un producto |
| POST | `/api/productos` | Crear producto |
| PUT | `/api/productos/{id}` | Actualizar producto |
| DELETE | `/api/productos/{id}` | Borrado lógico (`activo=false`) |
| GET | `/api/categorias` | Listar categorías |
| GET | `/api/categorias/{id}` | Detalle de categoría |
| POST | `/api/categorias` | Crear categoría |
| PUT | `/api/categorias/{id}` | Actualizar categoría |
| DELETE | `/api/categorias/{id}` | Eliminar categoría (sin productos asociados) |

Códigos de respuesta: `200`, `201`, `204`, `400` (validación o reglas de negocio) y `404` (recurso no encontrado).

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

- **Integrante 2 (JWT):** dejar `GET /api/productos/**` y `GET /api/categorias/**` como rutas públicas; `POST`, `PUT` y `DELETE` solo para administradores.
- **Integrante 3 (frontend):** el servicio `frontend/src/services/productoService.js` consume esta API y mapea `id → codigo`, `categoria.nombre → categoria` e `imagenUrl → imagen`.
- **Integrante 4:** las entidades `Producto` y `Categoria` se documentan en Swagger; tomar capturas de la interfaz para el documento de integración.

## CORS

`CorsConfig` habilita `http://localhost:3000` (Create React App) y `http://localhost:5173` (Vite) para `/api/**`.
