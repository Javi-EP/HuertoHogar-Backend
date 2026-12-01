package duoc.huertohogar.backend.controller;

import duoc.huertohogar.backend.config.OpenApiConfig;
import duoc.huertohogar.backend.dto.PedidoRequest;
import duoc.huertohogar.backend.dto.PedidoResponse;
import duoc.huertohogar.backend.service.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Órdenes de compra y su historial")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear pedido", description = "Crea una orden de compra para el usuario autenticado y descuenta el stock disponible")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, producto inactivo o stock insuficiente"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest solicitud,
                                @Parameter(hidden = true) Authentication autenticacion) {
        return pedidoService.crear(solicitud, autenticacion);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar pedido", description = "Reemplaza los detalles de la orden y ajusta el stock. Solo dueño o ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, producto inactivo o stock insuficiente"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido"),
            @ApiResponse(responseCode = "403", description = "No tienes permisos para acceder a este pedido"),
            @ApiResponse(responseCode = "404", description = "Pedido o producto no encontrado")
    })
    public PedidoResponse actualizar(@PathVariable Long id,
                                     @Valid @RequestBody PedidoRequest solicitud,
                                     @Parameter(hidden = true) Authentication autenticacion) {
        return pedidoService.actualizar(id, solicitud, autenticacion);
    }

    @GetMapping
    @Operation(summary = "Listar pedidos", description = "Devuelve los pedidos del usuario autenticado; ADMIN ve todos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial obtenido"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    })
    public List<PedidoResponse> listar(@Parameter(hidden = true) Authentication autenticacion) {
        return pedidoService.listar(autenticacion);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pedido", description = "Devuelve el pedido si pertenece al usuario autenticado o si es ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido"),
            @ApiResponse(responseCode = "403", description = "No tienes permisos para acceder a este pedido"),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public PedidoResponse obtener(@PathVariable Long id,
                                  @Parameter(hidden = true) Authentication autenticacion) {
        return pedidoService.obtener(id, autenticacion);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar pedido", description = "Elimina la orden y repone el stock. Solo dueño o ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pedido eliminado y stock repuesto"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido"),
            @ApiResponse(responseCode = "403", description = "No tienes permisos para acceder a este pedido"),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public void eliminar(@PathVariable Long id,
                         @Parameter(hidden = true) Authentication autenticacion) {
        pedidoService.eliminar(id, autenticacion);
    }
}
