package duoc.huertohogar.backend.service;

import duoc.huertohogar.backend.dto.CategoriaRequest;
import duoc.huertohogar.backend.dto.CategoriaResponse;
import duoc.huertohogar.backend.exception.BusinessException;
import duoc.huertohogar.backend.exception.ResourceNotFoundException;
import duoc.huertohogar.backend.model.Categoria;
import duoc.huertohogar.backend.repository.CategoriaRepository;
import duoc.huertohogar.backend.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream()
                .map(CategoriaResponse::from)
                .toList();
    }

    public CategoriaResponse obtener(Long id) {
        return CategoriaResponse.from(buscarCategoria(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest solicitud) {
        categoriaRepository.findByNombreIgnoreCase(solicitud.getNombre().trim())
                .ifPresent(categoria -> {
                    throw new BusinessException("Ya existe una categoría con ese nombre");
                });

        Categoria categoria = new Categoria(solicitud.getNombre().trim(),
                solicitud.getDescripcion());
        return CategoriaResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest solicitud) {
        Categoria categoria = buscarCategoria(id);
        categoriaRepository.findByNombreIgnoreCase(solicitud.getNombre().trim())
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> {
                    throw new BusinessException("Ya existe una categoría con ese nombre");
                });

        categoria.setNombre(solicitud.getNombre().trim());
        categoria.setDescripcion(solicitud.getDescripcion());
        return CategoriaResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarCategoria(id);
        if (productoRepository.existsByCategoriaId(categoria.getId())) {
            throw new BusinessException("No se puede eliminar una categoría con productos asociados");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoría no encontrada con id " + id));
    }
}
