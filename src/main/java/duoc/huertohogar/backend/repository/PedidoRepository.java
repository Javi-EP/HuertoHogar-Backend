package duoc.huertohogar.backend.repository;

import duoc.huertohogar.backend.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"detalles", "detalles.producto"})
    Optional<Pedido> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"detalles", "detalles.producto"})
    List<Pedido> findAllByOrderByFechaCreacionDesc();
}
