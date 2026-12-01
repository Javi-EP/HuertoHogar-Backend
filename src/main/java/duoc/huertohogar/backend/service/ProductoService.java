package duoc.huertohogar.backend.service;

import duoc.huertohogar.backend.dto.ProductoRequest;
import duoc.huertohogar.backend.dto.ProductoResponse;
import duoc.huertohogar.backend.exception.BusinessException;
import duoc.huertohogar.backend.exception.ResourceNotFoundException;
import duoc.huertohogar.backend.model.Categoria;
import duoc.huertohogar.backend.model.Producto;
import duoc.huertohogar.backend.repository.CategoriaRepository;
import duoc.huertohogar.backend.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<ProductoResponse> listar(Long categoriaId, String nombre, Boolean activo, boolean esAdmin) {
        Specification<Producto> filtros = (root, query, builder) -> builder.conjunction();

        boolean soloActivos = !esAdmin || Boolean.TRUE.equals(activo);
        if (soloActivos) {
            filtros = filtros.and((root, query, builder) -> builder.isTrue(root.get("activo")));
        } else if (Boolean.FALSE.equals(activo)) {
            filtros = filtros.and((root, query, builder) -> builder.isFalse(root.get("activo")));
        }
        if (categoriaId != null) {
            filtros = filtros.and((root, query, builder) ->
                    builder.equal(root.get("categoria").get("id"), categoriaId));
        }
        if (nombre != null && !nombre.isBlank()) {
            filtros = filtros.and((root, query, builder) ->
                    builder.like(builder.lower(root.get("nombre")),
                            "%" + nombre.trim().toLowerCase() + "%"));
        }

        return productoRepository.findAll(filtros, Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(ProductoResponse::from)
                .toList();
    }

    public ProductoResponse obtener(Long id) {
        return ProductoResponse.from(buscarProducto(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest solicitud) {
        validarReglasNegocio(solicitud);
        Producto producto = new Producto();
        aplicarSolicitud(producto, solicitud);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest solicitud) {
        validarReglasNegocio(solicitud);
        Producto producto = buscarProducto(id);
        aplicarSolicitud(producto, solicitud);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarProducto(id);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    private void validarReglasNegocio(ProductoRequest solicitud) {
        if (solicitud.getPrecio() != null && solicitud.getPrecio().signum() < 0) {
            throw new BusinessException("El precio del producto no puede ser negativo");
        }
        if (solicitud.getStock() != null && solicitud.getStock() < 0) {
            throw new BusinessException("El stock del producto no puede ser menor a cero");
        }
    }

    private void aplicarSolicitud(Producto producto, ProductoRequest solicitud) {
        Categoria categoria = categoriaRepository.findById(solicitud.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id "
                        + solicitud.getCategoriaId()));

        producto.setNombre(solicitud.getNombre().trim());
        producto.setDescripcion(solicitud.getDescripcion());
        producto.setPrecio(solicitud.getPrecio());
        producto.setStock(solicitud.getStock());
        producto.setImagenUrl(solicitud.getImagenUrl());
        producto.setUnidadMedida(solicitud.getUnidadMedida());
        producto.setActivo(solicitud.isActivo());
        producto.setCategoria(categoria);
    }

    private Producto buscarProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Producto no encontrado con id " + id));
    }
}
