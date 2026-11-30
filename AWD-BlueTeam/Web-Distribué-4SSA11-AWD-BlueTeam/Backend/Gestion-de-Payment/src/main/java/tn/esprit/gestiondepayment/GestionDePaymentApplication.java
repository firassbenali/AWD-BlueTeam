package tn.esprit.gestiondepayment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Payment Management microservice: paiements, factures and cautions (MongoDB).
 * Registers itself in Eureka and calls the Reservation service through OpenFeign.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients

public class GestionDePaymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionDePaymentApplication.class, args);
    }

}
