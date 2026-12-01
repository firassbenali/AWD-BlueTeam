package tn.esprit.carrental.insurance.config;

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

/**
 * Configuration Swagger / OpenAPI.
 *
 * Par défaut, springdoc annonce l'adresse interne du microservice (ex. http://169.254.x.x:8086) :
 * "Try it out" appelait alors le service directement, sans passer par la Gateway.
 *
 * Ici, le seul serveur déclaré est l'API Gateway (propriété app.gateway.url, défaut http://localhost:8090).
 * Toutes les requêtes envoyées depuis Swagger passent donc par la Gateway, qui les route
 * vers insurance-service via Eureka (lb://insurance-service) - même si Swagger est ouvert sur le port 8086.
 */
@Configuration
public class OpenApiConfig {

    @Value("${app.gateway.url:http://localhost:8090}")
    private String gatewayUrl;

    @Bean
    public OpenAPI insuranceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Insurance Service API")
                        .version("1.0.0")
                        .description("Formules d'assurance et sinistres - plateforme de location de voitures"))
                .servers(List.of(new Server()
                        .url(gatewayUrl)
                        .description("API Gateway (point d'entrée unique)")))
                // Bouton "Authorize" : le token JWT obtenu via POST /api/auth/login
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
