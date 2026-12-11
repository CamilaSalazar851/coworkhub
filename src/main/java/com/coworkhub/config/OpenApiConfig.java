package com.coworkhub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.Map;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    // Titulo y boton Authorize para pegar el token
    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info().title("CoWorkHub API").version("1.0")
                        .description("Gestion de miembros, salas, planes y reservas de coworking"))
                .components(new Components().addSecuritySchemes("bearer", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer"));
    }

    // Documenta las respuestas de error en todos los endpoints
    @Bean
    public OperationCustomizer errorResponses() {
        Map<String, String> errors = Map.of("400", "Datos invalidos", "401", "Sin token valido",
                "403", "Sin permiso", "404", "No existe", "409", "Regla de negocio o duplicado");
        return (operation, handler) -> {
            errors.forEach((code, text) -> operation.getResponses().addApiResponse(code, new ApiResponse()
                    .description(text)
                    .content(new Content().addMediaType("application/json", new MediaType().example(
                            Map.of("error", text, "codigo", "RN-01", "timestamp", "2030-06-03T13:00:00Z"))))));
            return operation;
        };
    }
}
