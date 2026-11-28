package duoc.huertohogar.backend.service;

import duoc.huertohogar.backend.dto.ProductoRequest;
import duoc.huertohogar.backend.dto.ProductoResponse;
import duoc.huertohogar.backend.exception.BusinessException;
import duoc.huertohogar.backend.exception.ResourceNotFoundException;
import duoc.huertohogar.backend.model.Categoria;
import duoc.huertohogar.backend.model.Producto;
import duoc.huertohogar.backend.repository.CategoriaRepository;
import duoc.huertohogar.backend.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService productoService;

    private ProductoRequest solicitudValida() {
        ProductoRequest solicitud = new ProductoRequest();
        solicitud.setNombre("Manzanas Fuji");
        solicitud.setDescripcion("Manzanas frescas");
        solicitud.setPrecio(new BigDecimal("1500"));
        solicitud.setStock(20);
        solicitud.setImagenUrl("/img/MANZANA-FUJI.jpg");
        solicitud.setUnidadMedida("kg");
        solicitud.setActivo(true);
        solicitud.setCategoriaId(1L);
        return solicitud;
    }

    @Test
    void crearRechazaPrecioNegativo() {
        ProductoRequest solicitud = solicitudValida();
        solicitud.setPrecio(new BigDecimal("-1"));

        assertThrows(BusinessException.class, () -> productoService.crear(solicitud));
        verifyNoInteractions(productoRepository, categoriaRepository);
    }

    @Test
    void crearRechazaStockNegativo() {
        ProductoRequest solicitud = solicitudValida();
        solicitud.setStock(-5);

        assertThrows(BusinessException.class, () -> productoService.crear(solicitud));
        verifyNoInteractions(productoRepository, categoriaRepository);
    }

    @Test
    void crearFallaSiLaCategoriaNoExiste() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productoService.crear(solicitudValida()));
    }

    @Test
    void crearGuardaElProductoConSuCategoria() {
        Categoria categoria = new Categoria("Frutas Frescas", "Frutas frescas");
        categoria.setId(1L);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductoResponse respuesta = productoService.crear(solicitudValida());

        assertEquals("Manzanas Fuji", respuesta.getNombre());
        assertEquals(new BigDecimal("1500"), respuesta.getPrecio());
        assertEquals("Frutas Frescas", respuesta.getCategoria().getNombre());
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void obtenerFallaSiElProductoNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoService.obtener(99L));
    }

    @Test
    void eliminarRealizaBorradoLogico() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setActivo(true);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        productoService.eliminar(1L);

        assertFalse(producto.isActivo());
        verify(productoRepository).save(producto);
    }
}
