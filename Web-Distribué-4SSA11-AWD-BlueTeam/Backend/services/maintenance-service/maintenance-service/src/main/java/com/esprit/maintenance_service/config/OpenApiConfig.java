package com.esprit.maintenance_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI maintenanceOpenApi(@Value("${app.gateway.url:http://localhost:8090}") String gatewayUrl) {
        return new OpenAPI()
                .info(new Info()
                        .title("Maintenance Service API")
                        .version("1.0.0")
                        .description("Garages et opérations de maintenance des véhicules"))
                // Swagger "Try it out" passe toujours par l'API Gateway
                .servers(List.of(new Server().url(gatewayUrl).description("API Gateway")))
                // Bouton "Authorize" : le token JWT obtenu via POST /api/auth/login
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
