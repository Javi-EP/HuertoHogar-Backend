package duoc.huertohogar.backend.controller;

import duoc.huertohogar.backend.config.OpenApiConfig;
import duoc.huertohogar.backend.dto.AuthResponse;
import duoc.huertohogar.backend.dto.LoginRequest;
import duoc.huertohogar.backend.dto.RegistroRequest;
import duoc.huertohogar.backend.dto.UsuarioResponse;
import duoc.huertohogar.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro, login y datos del usuario autenticado (JWT)")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registro")
    @Operation(summary = "Registrar usuario",
            description = "Crea una cuenta con rol ROLE_USER y devuelve un token JWT listo para usar")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o email ya registrado")
    })
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(solicitud));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión",
            description = "Valida email y contraseña y devuelve un token JWT. "
                    + "Copia el valor de 'token' y pégalo en el botón Authorize de Swagger.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login correcto"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Email o contraseña incorrectos")
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest solicitud) {
        return ResponseEntity.ok(authService.login(solicitud));
    }

    @GetMapping("/me")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @Operation(summary = "Usuario autenticado", description = "Devuelve los datos del dueño del token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Datos del usuario"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado")
    })
    public ResponseEntity<UsuarioResponse> perfil(@Parameter(hidden = true) Authentication autenticacion) {
        return ResponseEntity.ok(authService.obtenerPerfil(autenticacion.getName()));
    }
}
