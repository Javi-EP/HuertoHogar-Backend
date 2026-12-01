package duoc.huertohogar.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        LocalDateTime fechaCreacion,
        String estado,
        BigDecimal total,
        Long usuarioId,
        String usuarioEmail,
        List<DetallePedidoResponse> detalles
) {
}