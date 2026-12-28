package tn.esprit.gateway.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Deux modes de sécurité, choisis avec app.security.mode :
 *  - jwt (par défaut) : token créé par user-service, vérifié par JwtAuthenticationFilter.
 *  - keycloak         : token créé par Keycloak, vérifié ici (signature, émetteur, expiration, rôles).
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_PATHS = {
            "/api/users/register",
            "/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
            "/v3/api-docs/**", "/*/v3/api-docs/**", "/api/*/v3/api-docs/**",
            "/actuator/**"
    };

    /** Mode jwt : Spring Security laisse passer, c'est JwtAuthenticationFilter qui contrôle. */
    @Bean
    @ConditionalOnProperty(name = "app.security.mode", havingValue = "jwt", matchIfMissing = true)
    public SecurityWebFilterChain jwtModeFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange.anyExchange().permitAll())
                .build();
    }

    /** Mode keycloak : 401 sans token valide, 403 si le rôle ne suffit pas. */
    @Bean
    @ConditionalOnProperty(name = "app.security.mode", havingValue = "keycloak")
    public SecurityWebFilterChain keycloakFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        .pathMatchers(PUBLIC_PATHS).permitAll()
                        // Mêmes règles de rôle que JwtAuthenticationFilter
                        .pathMatchers(HttpMethod.DELETE).hasAnyRole("AGENT", "ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/api/claims/*/status").hasAnyRole("AGENT", "ADMIN")
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(
                        token -> Mono.just(new JwtAuthenticationToken(token, roles(token))))))
                .build();
    }

    /** Un client ne peut pas forger les en-têtes d'identité (comme en mode jwt). */
    @Bean
    @ConditionalOnProperty(name = "app.security.mode", havingValue = "keycloak")
    public GlobalFilter removeForgedHeadersFilter() {
        return (exchange, chain) -> chain.filter(exchange.mutate()
                .request(request -> request.headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-User-Email");
                    headers.remove("X-User-Role");
                }))
                .build());
    }

    /** Rôles Keycloak : ceux du realm (realm_access) et ceux du client gateway (resource_access). */
    static List<GrantedAuthority> roles(Jwt token) {
        Map<String, Object> clients = token.getClaimAsMap("resource_access");
        Object gateway = clients == null ? null : clients.get("gateway");
        return Stream.concat(names(token.getClaimAsMap("realm_access")), names(gateway))
                .distinct()
                .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }

    private static Stream<String> names(Object access) {
        if (access instanceof Map<?, ?> map && map.get("roles") instanceof Collection<?> roles) {
            return roles.stream().map(String::valueOf);
        }
        return Stream.empty();
    }
}
