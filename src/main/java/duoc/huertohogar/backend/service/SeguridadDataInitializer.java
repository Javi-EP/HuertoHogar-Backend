package duoc.huertohogar.backend.service;

import duoc.huertohogar.backend.model.NombreRol;
import duoc.huertohogar.backend.model.Rol;
import duoc.huertohogar.backend.model.Usuario;
import duoc.huertohogar.backend.repository.RolRepository;
import duoc.huertohogar.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

/**
 * Al iniciar crea los roles ROLE_ADMIN y ROLE_USER y un usuario administrador
 * (si todavía no existen), para poder probar las rutas protegidas desde el primer arranque.
 */
@Component
@RequiredArgsConstructor
public class SeguridadDataInitializer {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${huertohogar.admin.email}")
    private String adminEmail;

    @Value("${huertohogar.admin.password}")
    private String adminPassword;

    @Value("${huertohogar.admin.nombre:Administrador}")
    private String adminNombre;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void inicializar() {
        Rol rolAdmin = obtenerOCrear(NombreRol.ROLE_ADMIN);
        Rol rolUsuario = obtenerOCrear(NombreRol.ROLE_USER);

        String email = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (!usuarioRepository.existsByEmailIgnoreCase(email)) {
            Usuario admin = new Usuario(adminNombre, email, passwordEncoder.encode(adminPassword));
            admin.setRoles(new HashSet<>(Set.of(rolAdmin, rolUsuario)));
            usuarioRepository.save(admin);
        }
    }

    private Rol obtenerOCrear(NombreRol nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(new Rol(nombre)));
    }
}
