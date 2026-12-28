package tn.esprit.reservationservice.client;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Transmet à user-service le token reçu par reservation-service (Gateway -> Reservation -> User).
 * Utilisé seulement par UserClient : pas de @Configuration, sinon il s'appliquerait à tous les clients Feign.
 */
public class TokenRelayConfig {

    @Bean
    public RequestInterceptor tokenRelayInterceptor() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                String token = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (token != null) {
                    template.header(HttpHeaders.AUTHORIZATION, token);
                }
            }
        };
    }
}
