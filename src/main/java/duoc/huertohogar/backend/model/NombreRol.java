package duoc.huertohogar.backend.model;

/**
 * Roles disponibles en el sistema. Se guardan con el prefijo {@code ROLE_}
 * que Spring Security usa para {@code hasRole(...)}.
 */
public enum NombreRol {
    ROLE_ADMIN,
    ROLE_USER
}
