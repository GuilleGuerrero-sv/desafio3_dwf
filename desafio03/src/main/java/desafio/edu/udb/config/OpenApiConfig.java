package desafio.edu.udb.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Desafio03 - Event Booking API")
                        .version("1.0")
                        .description("""
                                API REST para la gestión de eventos y reservas.

                                **Roles disponibles:**
                                - `ROLE_USER` — Usuario registrado: puede ver eventos, crear y cancelar sus propias reservas.
                                - `ROLE_ADMIN` — Administrador: acceso completo, incluyendo gestión de eventos y listado de usuarios.

                                **Autenticación:**
                                Usa `/api/auth/login` para obtener un token JWT. Luego haz clic en **Authorize** e ingresa:
                                `Bearer <tu_token>`
                                """)
                        .contact(new Contact()
                                .name("UDB - Desafio 03")
                                .email("admin@udb.edu.sv")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Ingresa el token JWT obtenido en /api/auth/login")));
    }
}
