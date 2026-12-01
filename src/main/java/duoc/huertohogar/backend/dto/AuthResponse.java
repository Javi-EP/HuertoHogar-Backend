package duoc.huertohogar.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/** Respuesta de login y registro: el token JWT y los datos básicos del usuario. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String tipo = "Bearer";
    /** Milisegundos de validez del token desde que se emitió. */
    private long expiraEn;
    private Long id;
    private String nombre;
    private String email;
    private List<String> roles;
}
