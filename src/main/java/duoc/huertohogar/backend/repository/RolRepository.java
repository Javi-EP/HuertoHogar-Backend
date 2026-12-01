package duoc.huertohogar.backend.repository;

import duoc.huertohogar.backend.model.NombreRol;
import duoc.huertohogar.backend.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(NombreRol nombre);
}
