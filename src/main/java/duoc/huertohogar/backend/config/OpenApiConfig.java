package duoc.huertohogar.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    /** Nombre del esquema de seguridad que usan los endpoints protegidos (@SecurityRequirement). */
    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI huertoHogarOpenApi() {
        Info info = new Info()
                .title("HuertoHogar API")
                .version("1.0.0")
                .description("API REST del catálogo y las órdenes de compra de HuertoHogar.");

        SecurityScheme esquemaBearer = new SecurityScheme()
                .name(BEARER_AUTH)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Pega el token JWT obtenido en /api/auth/login.");

        return new OpenAPI()
                .info(info)
                .components(new Components().addSecuritySchemes(BEARER_AUTH, esquemaBearer));
    }
}
