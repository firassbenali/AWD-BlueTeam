package tn.esprit.carrental.insurance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Insurance Service : gère les formules d'assurance (Assurance) et les sinistres (Sinistre).
 * S'enregistre dans Eureka sous le nom "insurance-service".
 */
@SpringBootApplication
@EnableDiscoveryClient
public class InsuranceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InsuranceServiceApplication.class, args);
    }
}
