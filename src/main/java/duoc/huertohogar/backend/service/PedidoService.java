package duoc.huertohogar.backend.service;

import duoc.huertohogar.backend.dto.PedidoRequest;
import duoc.huertohogar.backend.dto.PedidoResponse;
import duoc.huertohogar.backend.dto.DetallePedidoResponse;
import duoc.huertohogar.backend.model.DetallePedido;
import duoc.huertohogar.backend.model.Pedido;
import duoc.huertohogar.backend.model.Producto;
import duoc.huertohogar.backend.repository.PedidoRepository;
import duoc.huertohogar.backend.repository.ProductoRepository;
import duoc.huertohogar.backend.exception.BusinessException;
import duoc.huertohogar.backend.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    @Transactional
    public PedidoResponse crear(PedidoRequest solicitud) {
        Pedido pedido = new Pedido();
        aplicarDetalles(pedido, cantidadesSolicitadas(solicitud), Map.of());
        return convertir(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse actualizar(Long id, PedidoRequest solicitud) {
        Pedido pedido = buscarPedidoDetallado(id);
        Map<Long, Integer> cantidadesAnteriores = cantidadesActuales(pedido);
        aplicarDetalles(pedido, cantidadesSolicitadas(solicitud), cantidadesAnteriores);
        return convertir(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAllByOrderByFechaCreacionDesc()
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id) {

        return convertir(buscarPedidoDetallado(id));
    }

    @Transactional
    public void eliminar(Long id) {

        Pedido pedido = buscarPedidoDetallado(id);
        Map<Long, Integer> cantidadesAnteriores = cantidadesActuales(pedido);
        Map<Long, Producto> productos = obtenerProductosBloqueados(cantidadesAnteriores.keySet());
        cantidadesAnteriores.forEach((productoId, cantidad) ->
                productos.get(productoId).setStock(productos.get(productoId).getStock() + cantidad));

        pedidoRepository.delete(pedido);
    }

    private void aplicarDetalles(Pedido pedido, Map<Long, Integer> cantidadesSolicitadas,
                                Map<Long, Integer> cantidadesAnteriores) {
        TreeSet<Long> idsProductos = new TreeSet<>(cantidadesAnteriores.keySet());
        idsProductos.addAll(cantidadesSolicitadas.keySet());
        Map<Long, Producto> productos = obtenerProductosBloqueados(idsProductos);

        cantidadesSolicitadas.forEach((productoId, cantidad) -> validarProductoDisponible(
                productos.get(productoId), cantidad,
                cantidadesAnteriores.getOrDefault(productoId, 0)));

        cantidadesAnteriores.forEach((productoId, cantidad) ->
                productos.get(productoId).setStock(productos.get(productoId).getStock() + cantidad));

        pedido.getDetalles().clear();
        BigDecimal total = BigDecimal.ZERO;

        for (var entrada : cantidadesSolicitadas.entrySet()) {
            Producto producto = productos.get(entrada.getKey());
            int cantidad = entrada.getValue();
            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);
            pedido.getDetalles().add(detalle);

            producto.setStock(producto.getStock() - cantidad);
            total = total.add(subtotal);
        }

        pedido.setTotal(total);
    }

    private Map<Long, Integer> cantidadesSolicitadas(PedidoRequest solicitud) {
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        solicitud.getDetalles().forEach(item -> cantidades.merge(
                item.getProductoId(), item.getCantidad(), this::sumarCantidades));
        return cantidades;
    }

    private int sumarCantidades(int cantidadActual, int cantidadNueva) {
        try {
            return Math.addExact(cantidadActual, cantidadNueva);
        } catch (ArithmeticException ex) {
            throw new BusinessException("La cantidad solicitada excede el máximo permitido");
        }
    }

    private Map<Long, Integer> cantidadesActuales(Pedido pedido) {
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        pedido.getDetalles().forEach(detalle -> cantidades.merge(
                detalle.getProducto().getId(), detalle.getCantidad(), Integer::sum));
        return cantidades;
    }

    private Map<Long, Producto> obtenerProductosBloqueados(Collection<Long> idsProductos) {
        Map<Long, Producto> productos = new LinkedHashMap<>();
        productoRepository.findAllByIdInForUpdate(idsProductos)
                .forEach(producto -> productos.put(producto.getId(), producto));

        idsProductos.forEach(id -> {
            if (!productos.containsKey(id)) {
                throw new ResourceNotFoundException("Producto no encontrado: " + id);
            }
        });
        return productos;
    }

    private void validarProductoDisponible(Producto producto, int cantidadSolicitada,
                                           int cantidadAnterior) {
        if (!producto.isActivo()) {
            throw new BusinessException("Producto no disponible: " + producto.getNombre());
        }
        if ((long) producto.getStock() + cantidadAnterior < cantidadSolicitada) {
            throw new BusinessException("Stock insuficiente para: " + producto.getNombre());
        }
    }

    private Pedido buscarPedidoDetallado(Long id) {
        return pedidoRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pedido no encontrado con id " + id));
    }

    private PedidoResponse convertir(Pedido pedido) {

        List<DetallePedidoResponse> detalles = pedido.getDetalles()
                .stream()
                .map(detalle -> new DetallePedidoResponse(
                        detalle.getProducto().getId(),
                        detalle.getProducto().getNombre(),
                        detalle.getCantidad(),
                        detalle.getPrecioUnitario(),
                        detalle.getSubtotal()
                ))
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getFechaCreacion(),
                pedido.getEstado(),
                pedido.getTotal(),
                detalles
        );
    }
}
