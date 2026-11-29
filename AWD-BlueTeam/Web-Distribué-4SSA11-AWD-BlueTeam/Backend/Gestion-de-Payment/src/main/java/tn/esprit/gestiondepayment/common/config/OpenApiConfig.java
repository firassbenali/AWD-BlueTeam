package tn.esprit.gestiondepayment.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI paymentOpenApi(@Value("${server.port:8084}") String port) {
        return new OpenAPI()
                .info(new Info()
                        .title("Payment Management API")
                        .version("1.0.0")
                        .description("Payment microservice: paiements, factures and cautions (MongoDB). "
                                + "Registered in Eureka as PAYMENT."))
                .servers(List.of(new Server().url("http://localhost:" + port).description("Local")));
    }
}
