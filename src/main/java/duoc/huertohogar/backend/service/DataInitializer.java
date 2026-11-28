package duoc.huertohogar.backend.service;

import duoc.huertohogar.backend.model.Categoria;
import duoc.huertohogar.backend.model.Producto;
import duoc.huertohogar.backend.repository.CategoriaRepository;
import duoc.huertohogar.backend.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "huertohogar.datos-iniciales", name = "activos",
        havingValue = "true", matchIfMissing = true)
public class DataInitializer {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void sembrarCatalogo() {
        if (productoRepository.count() > 0) {
            return;
        }

        List<Categoria> categorias = categoriaRepository.saveAll(List.of(
                new Categoria("Frutas Frescas", "Frutas frescas de temporada para el hogar."),
                new Categoria("Verduras Orgánicas", "Verduras cultivadas sin pesticidas."),
                new Categoria("Productos Orgánicos", "Productos naturales y orgánicos certificados."),
                new Categoria("Productos Lácteos", "Lácteos frescos de productores locales.")
        ));

        Map<String, Categoria> porNombre = categorias.stream()
                .collect(Collectors.toMap(Categoria::getNombre, Function.identity()));

        List<ProductoSemilla> semillas = List.of(
                new ProductoSemilla("Manzanas Fuji", "Manzanas Fuji crujientes y dulces.",
                        "1500", 40, "/img/MANZANA-FUJI.jpg", "kg", "Frutas Frescas"),
                new ProductoSemilla("Naranjas Valencia", "Naranjas Valencia jugosas y frescas.",
                        "1200", 35, "/img/naranja-valencia.webp", "kg", "Frutas Frescas"),
                new ProductoSemilla("Plátanos Cavendish", "Plátanos Cavendish de maduración natural.",
                        "990", 50, "/img/platano.jpg", "kg", "Frutas Frescas"),
                new ProductoSemilla("Zanahorias Orgánicas", "Zanahorias orgánicas recién cosechadas.",
                        "800", 30, "/img/zanahoria.jpg", "kg", "Verduras Orgánicas"),
                new ProductoSemilla("Espinacas Frescas", "Hojas de espinaca frescas y tiernas.",
                        "1100", 25, "/img/espinaca.jpg", "atado", "Verduras Orgánicas"),
                new ProductoSemilla("Pimientos Tricolores", "Pimientos rojos, amarillos y verdes.",
                        "1300", 20, "/img/pimenton.jpg", "kg", "Verduras Orgánicas"),
                new ProductoSemilla("Miel Orgánica", "Miel orgánica pura de apicultores locales.",
                        "4500", 15, "/img/miel.jpg", "unidad", "Productos Orgánicos"),
                new ProductoSemilla("Quinua Orgánica", "Quinua orgánica lavada y lista para cocinar.",
                        "3200", 18, "/img/quinoa.jpg", "kg", "Productos Orgánicos"),
                new ProductoSemilla("Leche Entera", "Leche entera fresca de ganado local.",
                        "1100", 28, "/img/leche.jpg", "litro", "Productos Lácteos")
        );

        List<Producto> productos = semillas.stream().map(semilla -> {
            Producto producto = new Producto();
            producto.setNombre(semilla.nombre());
            producto.setDescripcion(semilla.descripcion());
            producto.setPrecio(new BigDecimal(semilla.precio()));
            producto.setStock(semilla.stock());
            producto.setImagenUrl(semilla.imagenUrl());
            producto.setUnidadMedida(semilla.unidadMedida());
            producto.setActivo(true);
            producto.setCategoria(porNombre.get(semilla.categoria()));
            return producto;
        }).toList();

        productoRepository.saveAll(productos);
    }

    private record ProductoSemilla(String nombre, String descripcion, String precio,
                                   int stock, String imagenUrl, String unidadMedida,
                                   String categoria) {
    }
}
