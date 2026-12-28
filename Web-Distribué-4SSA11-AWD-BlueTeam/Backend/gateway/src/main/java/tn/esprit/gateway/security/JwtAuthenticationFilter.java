package tn.esprit.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

/**
 * Filtre global de la Gateway : TOUTE requête passe ici avant d'être routée vers un microservice.
 *
 *  1. Chemin public (login, inscription, Swagger, actuator) -> on laisse passer.
 *  2. Sinon on exige l'en-tête  Authorization: Bearer <token>   -> absent : 401
 *  3. On vérifie la signature et l'expiration du JWT (clé secrète partagée avec user-service) -> invalide : 401
 *  4. Contrôle des rôles : suppression et changement de statut d'un sinistre réservés à AGENT/ADMIN -> sinon 403
 *  5. On transmet au microservice l'identité vérifiée (X-User-Id, X-User-Email, X-User-Role).
 *
 * Les appels internes (Reservation -> User / Vehicle via OpenFeign + Eureka) ne passent pas par la Gateway.
 */
@Component
@ConditionalOnProperty(name = "app.security.mode", havingValue = "jwt", matchIfMissing = true)
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/**",                 // login
            "/api/users/register",          // inscription
            "/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
            "/v3/api-docs/**", "/*/v3/api-docs/**", "/api/*/v3/api-docs/**",   // Swagger unifié
            "/actuator/**");

    private static final Set<String> STAFF_ROLES = Set.of("AGENT", "ADMIN");

    private final AntPathMatcher matcher = new AntPathMatcher();
    private final SecretKey key;

    public JwtAuthenticationFilter(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (HttpMethod.OPTIONS.equals(request.getMethod()) || isPublic(path)) {
            return chain.filter(exchange);
        }

        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Token manquant : en-tête Authorization: Bearer <token> requis");
        }

        Claims claims;
        try {
            claims = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(header.substring(7).trim())
                    .getPayload();
        } catch (ExpiredJwtException e) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Token expiré : reconnectez-vous");
        } catch (JwtException | IllegalArgumentException e) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Token invalide");
        }

        String role = claims.get("role", String.class);
        if (requiresStaff(request.getMethod(), path) && !STAFF_ROLES.contains(role)) {
            return reject(exchange, HttpStatus.FORBIDDEN, "Accès refusé : action réservée aux rôles AGENT ou ADMIN");
        }

        Object userId = claims.get("userId");
        ServerHttpRequest authenticated = request.mutate()
                .headers(h -> {
                    h.remove("X-User-Id");          // un client ne peut pas forger ces en-têtes
                    h.remove("X-User-Email");
                    h.remove("X-User-Role");
                    h.set("X-User-Id", String.valueOf(userId));
                    h.set("X-User-Email", claims.getSubject());
                    h.set("X-User-Role", role);
                })
                .build();
        return chain.filter(exchange.mutate().request(authenticated).build());
    }

    private boolean isPublic(String path) {
        return PUBLIC_PATHS.stream().anyMatch(p -> matcher.match(p, path));
    }

    /** Règles de rôle (exemples) : DELETE partout, et PATCH du statut d'un sinistre. */
    private boolean requiresStaff(HttpMethod method, String path) {
        return HttpMethod.DELETE.equals(method)
                || (HttpMethod.PATCH.equals(method) && matcher.match("/api/claims/*/status", path));
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"status\":" + status.value() + ",\"error\":\"" + status.getReasonPhrase()
                + "\",\"message\":\"" + message + "\",\"path\":\"" + exchange.getRequest().getURI().getPath() + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1;   // avant le routage
    }
}
