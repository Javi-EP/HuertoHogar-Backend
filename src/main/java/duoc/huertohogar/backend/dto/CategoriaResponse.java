package duoc.huertohogar.backend.dto;

import duoc.huertohogar.backend.model.Categoria;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoriaResponse {

    private Long id;
    private String nombre;
    private String descripcion;

    public static CategoriaResponse from(Categoria categoria) {
        CategoriaResponse respuesta = new CategoriaResponse();
        respuesta.setId(categoria.getId());
        respuesta.setNombre(categoria.getNombre());
        respuesta.setDescripcion(categoria.getDescripcion());
        return respuesta;
    }
}
