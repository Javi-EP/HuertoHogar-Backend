package duoc.huertohogar.backend.controller;

import duoc.huertohogar.backend.dto.PedidoRequest;
import duoc.huertohogar.backend.dto.PedidoResponse;
import duoc.huertohogar.backend.service.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Órdenes de compra y su historial")
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear pedido", description = "Crea una orden de compra con sus detalles y descuenta el stock disponible")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, producto inactivo o stock insuficiente"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest solicitud) {
        return pedidoService.crear(solicitud);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar pedido", description = "Reemplaza los detalles de la orden y ajusta el stock en una transacción")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, producto inactivo o stock insuficiente"),
            @ApiResponse(responseCode = "404", description = "Pedido o producto no encontrado")
    })
    public PedidoResponse actualizar(@PathVariable Long id,
                                     @Valid @RequestBody PedidoRequest solicitud) {
        return pedidoService.actualizar(id, solicitud);
    }

    @GetMapping
    @Operation(summary = "Listar historial de pedidos", description = "Devuelve las órdenes de compra desde la más reciente")
    @ApiResponse(responseCode = "200", description = "Historial obtenido")
    public List<PedidoResponse> listar() {
        return pedidoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pedido", description = "Devuelve el encabezado y los detalles de una orden de compra")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public PedidoResponse obtener(@PathVariable Long id) {
        return pedidoService.obtener(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar pedido", description = "Elimina la orden y repone el stock de sus detalles")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pedido eliminado y stock repuesto"),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public void eliminar(@PathVariable Long id) {
        pedidoService.eliminar(id);
    }
}
