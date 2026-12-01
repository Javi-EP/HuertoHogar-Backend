package duoc.huertohogar.backend.service;

import duoc.huertohogar.backend.dto.AuthResponse;
import duoc.huertohogar.backend.dto.LoginRequest;
import duoc.huertohogar.backend.dto.RegistroRequest;
import duoc.huertohogar.backend.dto.UsuarioResponse;
import duoc.huertohogar.backend.exception.BusinessException;
import duoc.huertohogar.backend.exception.ResourceNotFoundException;
import duoc.huertohogar.backend.model.NombreRol;
import duoc.huertohogar.backend.model.Rol;
import duoc.huertohogar.backend.model.Usuario;
import duoc.huertohogar.backend.repository.RolRepository;
import duoc.huertohogar.backend.repository.UsuarioRepository;
import duoc.huertohogar.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    /** Registra un usuario nuevo con rol ROLE_USER y devuelve su token. */
    @Transactional
    public AuthResponse registrar(RegistroRequest solicitud) {
        String email = normalizarEmail(solicitud.getEmail());

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Ya existe un usuario registrado con el email " + email);
        }

        Rol rolUsuario = rolRepository.findByNombre(NombreRol.ROLE_USER)
                .orElseGet(() -> rolRepository.save(new Rol(NombreRol.ROLE_USER)));

        Usuario usuario = new Usuario(solicitud.getNombre().trim(), email,
                passwordEncoder.encode(solicitud.getPassword()));
        usuario.setRoles(new HashSet<>(Set.of(rolUsuario)));
        usuario = usuarioRepository.save(usuario);

        UserDetails detalles = userDetailsService.loadUserByUsername(usuario.getEmail());
        return construirRespuesta(usuario, jwtService.generarToken(detalles));
    }

    /**
     * Valida email y contraseña con Spring Security y devuelve un token nuevo.
     * Si las credenciales no son correctas se lanza BadCredentialsException (401).
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest solicitud) {
        String email = normalizarEmail(solicitud.getEmail());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, solicitud.getPassword()));

        Usuario usuario = buscarPorEmail(email);
        UserDetails detalles = userDetailsService.loadUserByUsername(usuario.getEmail());
        return construirRespuesta(usuario, jwtService.generarToken(detalles));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil(String email) {
        return UsuarioResponse.from(buscarPorEmail(email));
    }

    private Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + email));
    }

    private AuthResponse construirRespuesta(Usuario usuario, String token) {
        UsuarioResponse datos = UsuarioResponse.from(usuario);
        return new AuthResponse(token, "Bearer", jwtService.getExpiracionMs(),
                datos.getId(), datos.getNombre(), datos.getEmail(), datos.getRoles());
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
