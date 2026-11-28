package duoc.huertohogar.backend.dto;

import duoc.huertohogar.backend.model.Producto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductoResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
    private String imagenUrl;
    private String unidadMedida;
    private boolean activo;
    private CategoriaResumen categoria;

    public static ProductoResponse from(Producto producto) {
        ProductoResponse respuesta = new ProductoResponse();
        respuesta.setId(producto.getId());
        respuesta.setNombre(producto.getNombre());
        respuesta.setDescripcion(producto.getDescripcion());
        respuesta.setPrecio(producto.getPrecio());
        respuesta.setStock(producto.getStock());
        respuesta.setImagenUrl(producto.getImagenUrl());
        respuesta.setUnidadMedida(producto.getUnidadMedida());
        respuesta.setActivo(producto.isActivo());

        if (producto.getCategoria() != null) {
            CategoriaResumen resumen = new CategoriaResumen();
            resumen.setId(producto.getCategoria().getId());
            resumen.setNombre(producto.getCategoria().getNombre());
            respuesta.setCategoria(resumen);
        }

        return respuesta;
    }

    @Getter
    @Setter
    public static class CategoriaResumen {
        private Long id;
        private String nombre;
    }
}
