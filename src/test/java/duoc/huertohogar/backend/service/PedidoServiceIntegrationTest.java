package duoc.huertohogar.backend.service;

import duoc.huertohogar.backend.dto.DetallePedidoRequest;
import duoc.huertohogar.backend.dto.PedidoRequest;
import duoc.huertohogar.backend.dto.PedidoResponse;
import duoc.huertohogar.backend.exception.BusinessException;
import duoc.huertohogar.backend.exception.ResourceNotFoundException;
import duoc.huertohogar.backend.model.Categoria;
import duoc.huertohogar.backend.model.Producto;
import duoc.huertohogar.backend.repository.CategoriaRepository;
import duoc.huertohogar.backend.repository.PedidoRepository;
import duoc.huertohogar.backend.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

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

    @BeforeEach
    void limpiarBaseDeDatos() {
        pedidoRepository.deleteAll();
        productoRepository.deleteAll();
        categoriaRepository.deleteAll();
    }

    @Test
    void crearConsolidaDetallesYDescuentaStock() {
        Producto producto = crearProducto("Tomate", 10, true);

        PedidoResponse pedido = pedidoService.crear(solicitud(
                detalle(producto.getId(), 2), detalle(producto.getId(), 3)));

        assertEquals(1, pedido.detalles().size());
        assertEquals(5, pedido.detalles().getFirst().cantidad());
        assertEquals(new BigDecimal("7500.00"), pedido.total());
        assertEquals(5, productoRepository.findById(producto.getId()).orElseThrow().getStock());
        assertEquals(1, pedidoService.listar().size());
    }

    @Test
    void creacionConProductoInexistenteRevierteElDescuentoDeStock() {
        Producto producto = crearProducto("Lechuga", 4, true);

        assertThrows(ResourceNotFoundException.class, () -> pedidoService.crear(solicitud(
                detalle(producto.getId(), 2), detalle(9999L, 1))));

        assertEquals(0, pedidoRepository.count());
        assertEquals(4, productoRepository.findById(producto.getId()).orElseThrow().getStock());
    }

    @Test
    void crearRechazaProductoInactivoYStockInsuficiente() {
        Producto inactivo = crearProducto("Miel", 5, false);
        Producto sinStock = crearProducto("Avena", 1, true);

        assertThrows(BusinessException.class,
                () -> pedidoService.crear(solicitud(detalle(inactivo.getId(), 1))));
        assertThrows(BusinessException.class,
                () -> pedidoService.crear(solicitud(detalle(sinStock.getId(), 2))));

        assertEquals(0, pedidoRepository.count());
        assertEquals(5, productoRepository.findById(inactivo.getId()).orElseThrow().getStock());
        assertEquals(1, productoRepository.findById(sinStock.getId()).orElseThrow().getStock());
    }

    @Test
    void actualizarYEliminarAjustanElStockCorrectamente() {
        Producto producto = crearProducto("Papas", 10, true);
        PedidoResponse creado = pedidoService.crear(solicitud(detalle(producto.getId(), 2)));

        PedidoResponse actualizado = pedidoService.actualizar(creado.id(),
                solicitud(detalle(producto.getId(), 4)));

        assertEquals(4, actualizado.detalles().getFirst().cantidad());
        assertEquals(6, productoRepository.findById(producto.getId()).orElseThrow().getStock());

        pedidoService.eliminar(creado.id());

        assertEquals(0, pedidoRepository.count());
        assertEquals(10, productoRepository.findById(producto.getId()).orElseThrow().getStock());
    }

    @Test
    void historialDevuelveLosPedidosMasRecientesPrimero() {
        Producto producto = crearProducto("Zanahoria", 10, true);
        PedidoResponse primerPedido = pedidoService.crear(solicitud(detalle(producto.getId(), 1)));
        PedidoResponse ultimoPedido = pedidoService.crear(solicitud(detalle(producto.getId(), 1)));
        var pedidoAntiguo = pedidoRepository.findById(primerPedido.id()).orElseThrow();
        pedidoAntiguo.setFechaCreacion(LocalDateTime.now().minusDays(1));
        pedidoRepository.save(pedidoAntiguo);

        List<PedidoResponse> historial = pedidoService.listar();

        assertEquals(ultimoPedido.id(), historial.getFirst().id());
        assertEquals(primerPedido.id(), historial.getLast().id());
    }

    private Producto crearProducto(String nombre, int stock, boolean activo) {
        Categoria categoria = categoriaRepository.save(new Categoria("Categoría " + nombre, "Prueba"));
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
