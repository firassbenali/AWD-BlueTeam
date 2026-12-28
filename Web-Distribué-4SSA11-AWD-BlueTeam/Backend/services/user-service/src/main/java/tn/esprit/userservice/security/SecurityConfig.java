package tn.esprit.userservice.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Deux modes, choisis avec app.security.mode (comme dans la Gateway) :
 *  - jwt (par défaut) : le service fait confiance à la Gateway, comme avant.
 *  - keycloak         : le service vérifie lui-même le token Keycloak et les rôles.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    @ConditionalOnProperty(name = "app.security.mode", havingValue = "jwt", matchIfMissing = true)
    public SecurityFilterChain jwtModeFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))   // console H2
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "app.security.mode", havingValue = "keycloak")
    public SecurityFilterChain keycloakFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/users/register", "/api/auth/**", "/error",
                                "/swagger-ui.html", "/swagger-ui/**",
                                "/api/users/v3/api-docs/**", "/actuator/**").permitAll()
                        // La liste de tous les utilisateurs est réservée au personnel
                        .requestMatchers(HttpMethod.GET, "/api/users").hasAnyRole("AGENT", "ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(
                        token -> new JwtAuthenticationToken(token, roles(token)))))
                .build();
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
