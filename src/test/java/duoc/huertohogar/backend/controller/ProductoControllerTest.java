package duoc.huertohogar.backend.controller;

import duoc.huertohogar.backend.config.SecurityConfig;
import duoc.huertohogar.backend.dto.ProductoResponse;
import duoc.huertohogar.backend.exception.ResourceNotFoundException;
import duoc.huertohogar.backend.security.JwtService;
import duoc.huertohogar.backend.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductoController.class)
@Import(SecurityConfig.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;

    // Dependencias de SecurityConfig / filtro JWT (no se usan: los tests usan @WithMockUser).
    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void listarDevuelve200ConElCatalogo() throws Exception {
        ProductoResponse producto = new ProductoResponse();
        producto.setId(1L);
        producto.setNombre("Manzanas Fuji");
        producto.setPrecio(new BigDecimal("1500"));
        when(productoService.listar(nullable(Long.class), nullable(String.class), anyBoolean(), anyBoolean()))
                .thenReturn(List.of(producto));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Manzanas Fuji"));
    }

    @Test
    void obtenerInexistenteDevuelve404() throws Exception {
        when(productoService.obtener(anyLong()))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado con id 99"));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void crearConDatosInvalidosDevuelve400() throws Exception {
        String cuerpo = """
                {
                  "nombre": "",
                  "precio": -1,
                  "stock": -2,
                  "unidadMedida": "",
                  "categoriaId": null
                }
                """;

        mockMvc.perform(post("/api/productos")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists());
    }

    @Test
    void eliminarInexistenteDevuelve404() throws Exception {
        doThrow(new ResourceNotFoundException("Producto no encontrado con id 99"))
                .when(productoService).eliminar(99L);

        mockMvc.perform(delete("/api/productos/99").with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        verifyNoInteractions(productoService);
    }

    @Test
    void crearConRolUserDevuelve403() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .with(user("cliente").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verifyNoInteractions(productoService);
    }

    @Test
    void eliminarConRolUserDevuelve403() throws Exception {
        mockMvc.perform(delete("/api/productos/1").with(user("cliente").roles("USER")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productoService);
    }
}
