package duoc.huertohogar.backend.dto;

import duoc.huertohogar.backend.model.Usuario;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String email;
    private List<String> roles;

    public static UsuarioResponse from(Usuario usuario) {
        UsuarioResponse respuesta = new UsuarioResponse();
        respuesta.setId(usuario.getId());
        respuesta.setNombre(usuario.getNombre());
        respuesta.setEmail(usuario.getEmail());
        respuesta.setRoles(usuario.getRoles().stream()
                .map(rol -> rol.getNombre().name())
                .sorted()
                .toList());
        return respuesta;
    }
}
