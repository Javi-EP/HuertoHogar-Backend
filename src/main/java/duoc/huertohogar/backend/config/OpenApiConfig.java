package duoc.huertohogar.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI huertoHogarOpenApi() {
        Info info = new Info()
                .title("HuertoHogar API")
                .version("1.0.0")
                .description("API REST del catálogo de productos: categorías, productos y búsqueda.");

        return new OpenAPI().info(info);
    }
}
