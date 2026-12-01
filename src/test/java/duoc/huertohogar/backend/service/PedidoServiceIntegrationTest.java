package duoc.huertohogar.backend.service;

import duoc.huertohogar.backend.dto.DetallePedidoRequest;
import duoc.huertohogar.backend.dto.PedidoRequest;
import duoc.huertohogar.backend.dto.PedidoResponse;
import duoc.huertohogar.backend.exception.BusinessException;
import duoc.huertohogar.backend.exception.ResourceNotFoundException;
import duoc.huertohogar.backend.model.Categoria;
import duoc.huertohogar.backend.model.NombreRol;
import duoc.huertohogar.backend.model.Producto;
import duoc.huertohogar.backend.model.Rol;
import duoc.huertohogar.backend.model.Usuario;
import duoc.huertohogar.backend.repository.CategoriaRepository;
import duoc.huertohogar.backend.repository.PedidoRepository;
import duoc.huertohogar.backend.repository.ProductoRepository;
import duoc.huertohogar.backend.repository.RolRepository;
import duoc.huertohogar.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class PedidoServiceIntegrationTest {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    private Usuario usuario;
    private Authentication authUsuario;
    private Authentication authAdmin;

    @BeforeEach
    void limpiarBaseDeDatos() {
        pedidoRepository.deleteAll();
        productoRepository.deleteAll();
        categoriaRepository.deleteAll();
        usuarioRepository.deleteAll();
        rolRepository.deleteAll();

        Rol rolUser = rolRepository.save(new Rol(NombreRol.ROLE_USER));
        rolRepository.save(new Rol(NombreRol.ROLE_ADMIN));
        usuario = new Usuario("Cliente", "cliente@test.cl", "secret");
        usuario.setRoles(new java.util.HashSet<>(java.util.Set.of(rolUser)));
        usuario = usuarioRepository.save(usuario);

        authUsuario = new UsernamePasswordAuthenticationToken(usuario.getEmail(), null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
        authAdmin = new UsernamePasswordAuthenticationToken("admin@test.cl", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    @Test
    void crearConsolidaDetallesYDescuentaStock() {
        Producto producto = crearProducto("Tomate", 10, true);

        PedidoResponse pedido = pedidoService.crear(solicitud(
                detalle(producto.getId(), 2), detalle(producto.getId(), 3)), authUsuario);

        assertEquals(1, pedido.detalles().size());
        assertEquals(5, pedido.detalles().getFirst().cantidad());
        assertEquals(new BigDecimal("7500.00"), pedido.total());
        assertEquals(5, productoRepository.findById(producto.getId()).orElseThrow().getStock());
        assertEquals(1, pedidoService.listar(authUsuario).size());
    }

    @Test
    void creacionConProductoInexistenteRevierteElDescuentoDeStock() {
        Producto producto = crearProducto("Lechuga", 4, true);

        assertThrows(ResourceNotFoundException.class, () -> pedidoService.crear(solicitud(
                detalle(producto.getId(), 2), detalle(9999L, 1)), authUsuario));

        assertEquals(0, pedidoRepository.count());
        assertEquals(4, productoRepository.findById(producto.getId()).orElseThrow().getStock());
    }

    @Test
    void crearRechazaProductoInactivoYStockInsuficiente() {
        Producto inactivo = crearProducto("Miel", 5, false);
        Producto sinStock = crearProducto("Avena", 1, true);

        assertThrows(BusinessException.class,
                () -> pedidoService.crear(solicitud(detalle(inactivo.getId(), 1)), authUsuario));
        assertThrows(BusinessException.class,
                () -> pedidoService.crear(solicitud(detalle(sinStock.getId(), 2)), authUsuario));

        assertEquals(0, pedidoRepository.count());
        assertEquals(5, productoRepository.findById(inactivo.getId()).orElseThrow().getStock());
        assertEquals(1, productoRepository.findById(sinStock.getId()).orElseThrow().getStock());
    }

    @Test
    void actualizarYEliminarAjustanElStockCorrectamente() {
        Producto producto = crearProducto("Papas", 10, true);
        PedidoResponse creado = pedidoService.crear(solicitud(detalle(producto.getId(), 2)), authUsuario);

        PedidoResponse actualizado = pedidoService.actualizar(creado.id(),
                solicitud(detalle(producto.getId(), 4)), authUsuario);

        assertEquals(4, actualizado.detalles().getFirst().cantidad());
        assertEquals(6, productoRepository.findById(producto.getId()).orElseThrow().getStock());

        pedidoService.eliminar(creado.id(), authUsuario);

        assertEquals(0, pedidoRepository.count());
        assertEquals(10, productoRepository.findById(producto.getId()).orElseThrow().getStock());
    }

    @Test
    void historialDevuelveLosPedidosMasRecientesPrimero() {
        Producto producto = crearProducto("Zanahoria", 10, true);
        PedidoResponse primerPedido = pedidoService.crear(solicitud(detalle(producto.getId(), 1)), authUsuario);
        PedidoResponse ultimoPedido = pedidoService.crear(solicitud(detalle(producto.getId(), 1)), authUsuario);
        var pedidoAntiguo = pedidoRepository.findById(primerPedido.id()).orElseThrow();
        pedidoAntiguo.setFechaCreacion(LocalDateTime.now().minusDays(1));
        pedidoRepository.save(pedidoAntiguo);

        List<PedidoResponse> historial = pedidoService.listar(authUsuario);

        assertEquals(ultimoPedido.id(), historial.getFirst().id());
        assertEquals(primerPedido.id(), historial.getLast().id());
    }

    private Producto crearProducto(String nombre, int stock, boolean activo) {
        Categoria categoria = categoriaRepository.save(new Categoria("CategorÃ­a " + nombre, "Prueba"));
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion("Producto de prueba");
        producto.setPrecio(new BigDecimal("1500.00"));
        producto.setStock(stock);
        producto.setUnidadMedida("unidad");
        producto.setActivo(activo);
        producto.setCategoria(categoria);
        return productoRepository.save(producto);
    }

    private PedidoRequest solicitud(DetallePedidoRequest... detalles) {
        PedidoRequest solicitud = new PedidoRequest();
        solicitud.setDetalles(List.of(detalles));
        return solicitud;
    }

    private DetallePedidoRequest detalle(Long productoId, int cantidad) {
        DetallePedidoRequest detalle = new DetallePedidoRequest();
        detalle.setProductoId(productoId);
        detalle.setCantidad(cantidad);
        return detalle;
    }
}

